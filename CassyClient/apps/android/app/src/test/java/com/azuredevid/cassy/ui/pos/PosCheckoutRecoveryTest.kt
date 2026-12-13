package com.azuredevid.cassy.ui.pos

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.azuredevid.cassy.core.security.AeadCipher
import com.azuredevid.cassy.data.local.PosCheckoutJournal
import com.azuredevid.cassy.domain.error.DomainError
import com.azuredevid.cassy.domain.error.DomainException
import com.azuredevid.cassy.domain.model.CreatePosOrderInput
import com.azuredevid.cassy.domain.model.CreatePosOrderItemInput
import com.azuredevid.cassy.domain.model.InitiatePosPaymentInput
import com.azuredevid.cassy.domain.model.InitiatePosPaymentResult
import com.azuredevid.cassy.domain.model.PosOrder
import com.azuredevid.cassy.domain.model.PosOrderDetail
import com.azuredevid.cassy.domain.model.PosPaymentAttempt
import com.azuredevid.cassy.domain.repository.PosOrderRepository
import java.io.IOException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class PosCheckoutRecoveryTest {
    @get:Rule val folder = TemporaryFolder()

    private val orderInput = CreatePosOrderInput(
        idempotencyKey = "order-key",
        tableNumber = "M-01",
        customerName = "Tamu",
        orderType = "dine_in",
        expectedTotal = 32_000,
        expectedQuoteFingerprint = "quote-original",
        items = listOf(CreatePosOrderItemInput("menu", 1, "Tanpa es", "variant"))
    )
    private val edc = InitiatePosPaymentInput(
        orderId = "",
        idempotencyKey = "payment-key",
        method = "edc",
        reconciliationRef = "EDC-reference"
    )

    @Test
    fun `lost order response survives reopening storage and keeps the original EDC slip`() = runTest {
        val journalJob = Job()
        val first = journal(CoroutineScope(backgroundScope.coroutineContext + journalJob))
        val backend = RecordingBackend().apply { loseNextOrderResponse = true }
        val initial = PosCheckoutRecovery(backend, first) { STORE }
        assertTrue(initial.createOrder(STORE, orderInput, edc).isFailure)
        assertTrue(backend.paymentRequests.isEmpty())
        assertEquals(edc, first.read(STORE)?.payment)

        journalJob.cancelAndJoin()
        val reopened = journal(backgroundScope)
        val recovery = PosCheckoutRecovery(backend, reopened) { STORE }
        val result = recovery.recover(STORE).getOrThrow()
        assertEquals(settledOrder, result.order)
        assertEquals(listOf(orderInput, orderInput), backend.orderRequests)
        assertEquals(listOf(edc.copy(orderId = settledOrder.id)), backend.paymentRequests)
        assertEquals(1, backend.orders.size)
        assertEquals(1, backend.payments.size)
        recovery.completePayment(STORE, settledOrder.id)
        assertNull(reopened.read(STORE))
    }

    @Test
    fun `lost payment response replays the same cash tender after coordinator recreation`() = runTest {
        val journal = journal(backgroundScope)
        val backend = RecordingBackend().apply { loseNextPaymentResponse = true }
        val input = edc.copy(
            orderId = settledOrder.id,
            method = "cash",
            drawerId = "drawer",
            reconciliationRef = null,
            cashTenderedAmount = 50_000
        )
        val initial = PosCheckoutRecovery(backend, journal) { STORE }
        assertTrue(initial.initiatePayment(STORE, input, createdOrderKey = null).isFailure)
        val recovery = PosCheckoutRecovery(backend, journal) { STORE }
        assertTrue(recovery.recover(STORE).getOrThrow().payment!!.isIdempotentReplay)
        assertEquals(listOf(input, input), backend.paymentRequests)
        assertEquals(1, backend.payments.size)
        assertTrue(backend.orderRequests.isEmpty())
    }

    @Test
    fun `an unresolved checkout cannot be overwritten or replayed for another outlet`() = runTest {
        val journal = journal(backgroundScope)
        val backend = RecordingBackend().apply { loseNextOrderResponse = true }
        var scope = STORE
        val recovery = PosCheckoutRecovery(backend, journal) { scope }
        assertTrue(recovery.createOrder(STORE, orderInput, edc).isFailure)
        val otherOrder = orderInput.copy(idempotencyKey = "other-order", expectedTotal = 44_000)
        assertTrue(recovery.createOrder(STORE, otherOrder, edc).isFailure)
        scope = "other-server/outlet/staff"
        assertTrue(recovery.recover(STORE).isFailure)
        assertTrue(recovery.recover(scope).isFailure)
        assertEquals(listOf(orderInput), backend.orderRequests)
        assertEquals(orderInput, journal.read(STORE)?.order)
    }

    @Test
    fun `a rejected request releases the journal without starting another method`() = runTest {
        val journal = journal(backgroundScope)
        val backend = RecordingBackend().apply { invalid = true }
        val recovery = PosCheckoutRecovery(backend, journal) { STORE }
        assertTrue(recovery.createOrder(STORE, orderInput, edc).isFailure)
        assertNull(journal.read(STORE))
        assertTrue(backend.paymentRequests.isEmpty())
    }

    @Test
    fun `an expired quote after a lost order request releases the checkout without payment`() = runTest {
        val journal = journal(backgroundScope)
        val backend = RecordingBackend().apply { loseNextOrderResponse = true }
        val recovery = PosCheckoutRecovery(backend, journal) { STORE }
        assertTrue(recovery.createOrder(STORE, orderInput, edc).isFailure)
        backend.orders.clear() // Model a request that never reached the server.
        backend.quoteChanged = true
        assertTrue(recovery.recover(STORE).isFailure)
        assertNull(journal.read(STORE))
        assertTrue(backend.paymentRequests.isEmpty())
    }

    @Test
    fun `QRIS timeout preserves the exact attempt rather than requesting another QR`() = runTest {
        val journal = journal(backgroundScope)
        val backend = RecordingBackend().apply { loseNextPaymentResponse = true }
        val qr = edc.copy(orderId = settledOrder.id, method = "qris", reconciliationRef = null, splitId = "share")
        val recovery = PosCheckoutRecovery(backend, journal) { STORE }
        assertTrue(recovery.initiatePayment(STORE, qr, createdOrderKey = null).isFailure)
        assertEquals("pending", recovery.recover(STORE).getOrThrow().payment?.payment?.status)
        assertEquals(listOf(qr, qr), backend.paymentRequests)
        assertEquals(1, backend.payments.size)
        assertEquals(qr, journal.read(STORE)?.payment)
    }

    private fun journal(scope: CoroutineScope) = PosCheckoutJournal(
        PreferenceDataStoreFactory.create(scope = scope) { folder.root.resolve("checkout.preferences_pb") },
        object : AeadCipher {
            override fun encrypt(plaintext: ByteArray, associatedData: ByteArray): ByteArray = associatedData + plaintext
            override fun decrypt(ciphertext: ByteArray, associatedData: ByteArray): ByteArray {
                check(ciphertext.copyOf(associatedData.size).contentEquals(associatedData))
                return ciphertext.copyOfRange(associatedData.size, ciphertext.size)
            }
        }
    )

    private class RecordingBackend : PosOrderRepository {
        var loseNextOrderResponse = false
        var loseNextPaymentResponse = false
        var invalid = false
        var quoteChanged = false
        val orderRequests = mutableListOf<CreatePosOrderInput>()
        val paymentRequests = mutableListOf<InitiatePosPaymentInput>()
        val orders = mutableMapOf<String, PosOrder>()
        val payments = mutableMapOf<String, InitiatePosPaymentResult>()

        override suspend fun createOrder(input: CreatePosOrderInput): Result<PosOrder> {
            orderRequests += input
            if (invalid) return Result.failure(DomainException(DomainError.Validation("invalid input")))
            if (quoteChanged) return Result.failure(DomainException(DomainError.Conflict("quote changed", "QUOTE_CHANGED")))
            val result = orders.getOrPut(input.idempotencyKey) { settledOrder.copy(paymentStatus = "unpaid") }
            if (loseNextOrderResponse) {
                loseNextOrderResponse = false
                return Result.failure(IOException("response lost after commit"))
            }
            return Result.success(result)
        }

        override suspend fun initiatePayment(input: InitiatePosPaymentInput): Result<InitiatePosPaymentResult> {
            paymentRequests += input
            val replay = input.idempotencyKey in payments
            val result = payments.getOrPut(input.idempotencyKey) {
                val isQr = input.method == "qris"
                InitiatePosPaymentResult(
                    payment = PosPaymentAttempt(
                        id = "payment",
                        providerOrderId = "provider",
                        method = input.method,
                        status = if (isQr) "pending" else "settled",
                        amount = settledOrder.totalAmount
                    ),
                    order = if (isQr) settledOrder.copy(paymentStatus = "pending") else settledOrder
                )
            }
            if (loseNextPaymentResponse) {
                loseNextPaymentResponse = false
                return Result.failure(IOException("response lost after settlement"))
            }
            return Result.success(result.copy(isIdempotentReplay = replay))
        }

        override suspend fun getOrder(orderId: String) = Result.success(PosOrderDetail(settledOrder))
    }

    private companion object {
        const val STORE = "sandbox/outlet/staff"
        val settledOrder = PosOrder("order", "A-001", paymentStatus = "paid", totalAmount = 32_000)
    }
}

package com.azuredevid.cassy.ui.pos

import com.azuredevid.cassy.core.coroutines.runCatchingCancellable
import com.azuredevid.cassy.data.local.PendingPosCheckout
import com.azuredevid.cassy.data.local.PosCheckoutJournal
import com.azuredevid.cassy.domain.error.DomainError
import com.azuredevid.cassy.domain.error.DomainException
import com.azuredevid.cassy.domain.model.CreatePosOrderInput
import com.azuredevid.cassy.domain.model.InitiatePosPaymentInput
import com.azuredevid.cassy.domain.model.InitiatePosPaymentResult
import com.azuredevid.cassy.domain.model.PosOrder
import com.azuredevid.cassy.domain.repository.PosOrderRepository

internal data class RecoveredPosCheckout(
    val order: PosOrder,
    val payment: InitiatePosPaymentResult?,
    val key: String
)

/** Replays the original request only on an explicit recovery action, with its original keys and tender. */
internal class PosCheckoutRecovery(
    private val repository: PosOrderRepository,
    private val journal: PosCheckoutJournal?,
    private val activeScope: () -> String?
) {
    val scope: String? get() = activeScope()

    suspend fun createOrder(
        scope: String?,
        input: CreatePosOrderInput,
        payment: InitiatePosPaymentInput?
    ): Result<PosOrder> = runCatchingCancellable {
        if (journal == null) return@runCatchingCancellable repository.createOrder(input).getOrThrow()
        val current = requireActiveScope(scope)
        val attempt = PendingPosCheckout(order = input, payment = payment)
        check(journal.write(current, attempt))
        requireActiveScope(current)
        send(current, attempt.key, firstSend = true) { repository.createOrder(input) }
            .also { requireActiveScope(current) }
    }

    suspend fun initiatePayment(
        scope: String?,
        input: InitiatePosPaymentInput,
        createdOrderKey: String?
    ): Result<InitiatePosPaymentResult> = runCatchingCancellable {
        if (journal == null) return@runCatchingCancellable repository.initiatePayment(input).getOrThrow()
        val current = requireActiveScope(scope)
        val attempt = PendingPosCheckout(payment = input)
        check(journal.write(current, attempt, replaceKey = createdOrderKey))
        requireActiveScope(current)
        send(current, attempt.key, firstSend = true) { repository.initiatePayment(input) }
            .also { requireActiveScope(current) }
    }

    suspend fun recover(scope: String?): Result<RecoveredPosCheckout> = runCatchingCancellable {
        val store = checkNotNull(journal)
        val current = requireActiveScope(scope)
        val attempt = checkNotNull(store.read(current))
        requireActiveScope(current)
        val created = attempt.order?.let { input ->
            send(current, attempt.key, firstSend = false) { repository.createOrder(input) }
        }
        val originalPayment = attempt.payment
        if (originalPayment == null) {
            return@runCatchingCancellable RecoveredPosCheckout(checkNotNull(created), payment = null, key = attempt.key)
        }
        val input = originalPayment.copy(orderId = created?.id ?: originalPayment.orderId)
        if (attempt.order != null) {
            check(store.write(current, PendingPosCheckout(payment = input), replaceKey = attempt.key))
        }
        requireActiveScope(current)
        val payment = send(current, input.idempotencyKey, firstSend = false) {
            repository.initiatePayment(input)
        }
        requireActiveScope(current)
        val order = payment.order ?: repository.getOrder(input.orderId).getOrThrow().order
        requireActiveScope(current)
        RecoveredPosCheckout(order, payment, key = input.idempotencyKey)
    }

    suspend fun complete(scope: String?, key: String): Boolean {
        val store = journal ?: return true
        return scope != null && store.clear(scope, key)
    }

    suspend fun completePayment(scope: String?, orderId: String): Boolean {
        val store = journal ?: return true
        if (scope == null) return false
        val attempt = store.read(scope) ?: return true
        return attempt.payment?.orderId == orderId && store.clear(scope, attempt.key)
    }

    private fun requireActiveScope(scope: String?): String {
        if (scope == null || activeScope() != scope) throw DomainException(DomainError.NoStaffSession())
        return scope
    }

    private suspend fun <T> send(
        scope: String,
        key: String,
        firstSend: Boolean,
        request: suspend () -> Result<T>
    ): T = request().getOrElse { error ->
        val domain = (error as? DomainException)?.error
        // A rejected validation has no accepted mutation. A transient rejection of a replay
        // does not resolve an earlier timeout, so preserve it until the request is reconciled.
        if (domain is DomainError.Validation ||
            (domain is DomainError.Conflict && domain.code == "QUOTE_CHANGED") ||
            (firstSend && (domain is DomainError.RateLimited || domain is DomainError.Forbidden ||
                domain is DomainError.Unauthorized || domain is DomainError.NoStaffSession ||
                (domain is DomainError.Conflict && domain.code != "IDEMPOTENCY_CONFLICT")))
        ) {
            journal?.clear(scope, key)
        }
        throw error
    }
}

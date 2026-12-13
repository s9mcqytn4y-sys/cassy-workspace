package com.azuredevid.cassy.ui.kds

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SoupKitchen
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.azuredevid.cassy.R
import com.azuredevid.cassy.domain.model.KdsTicket
import com.azuredevid.cassy.domain.model.KdsTicketStatus
import com.azuredevid.cassy.ui.designsystem.CassyDimens
import com.azuredevid.cassy.ui.designsystem.CassyEmptyState
import com.azuredevid.cassy.ui.designsystem.CassyErrorBanner
import com.azuredevid.cassy.ui.designsystem.CassySnackbarHost
import com.azuredevid.cassy.ui.designsystem.showCassySnackbar
import com.azuredevid.cassy.ui.kds.components.KdsConnectionBanner
import com.azuredevid.cassy.ui.kds.components.KdsStationSelector
import com.azuredevid.cassy.ui.kds.components.KdsTicketCard
import com.azuredevid.cassy.ui.kds.components.labelRes
import org.koin.androidx.compose.koinViewModel

/**
 * Kitchen Display System (Release One PR 8). Three columns, Queued, Preparing, Ready, oldest ticket on
 * top. A persistent banner shows when live updates stop; snackbars only report actions.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KdsScreen(
    /** Null when the board is this device's home (RoleGate), so there is nowhere to go back to. */
    onNavigateBack: (() -> Unit)?,
    modifier: Modifier = Modifier,
    viewModel: KdsViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is KdsUiEffect.ShowMessage -> snackbarHostState.showCassySnackbar(
                    message = when (val m = effect.message) {
                        is KdsMessage.Res -> context.getString(m.id)
                        is KdsMessage.Server -> m.text
                    },
                    tone = effect.tone
                )
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { CassySnackbarHost(hostState = snackbarHostState) },
        topBar = {
            BoxWithConstraints {
                val compactHeader = maxWidth < 840.dp
                Column {
                    TopAppBar(
                        title = {
                            Text(
                                text = state.station?.let { stringResource(R.string.kds_title_station, stringResource(it.labelRes())) }
                                    ?: stringResource(R.string.kds_title),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
                        navigationIcon = {
                            if (onNavigateBack != null) {
                                IconButton(onClick = onNavigateBack) {
                                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.a11y_navigate_back))
                                }
                            }
                        },
                        actions = {
                            if (!compactHeader) {
                                KdsStationSelector(
                                    stations = state.availableStations,
                                    selected = state.station,
                                    onSelect = viewModel::selectStation,
                                    modifier = Modifier.padding(end = CassyDimens.SpaceSm)
                                )
                            }
                            IconButton(onClick = viewModel::refresh) {
                                Icon(Icons.Rounded.Refresh, contentDescription = stringResource(R.string.a11y_refresh))
                            }
                        }
                    )
                    if (compactHeader) {
                        KdsStationSelector(
                            stations = state.availableStations,
                            selected = state.station,
                            onSelect = viewModel::selectStation,
                            modifier = Modifier.padding(
                                horizontal = CassyDimens.SpaceLg,
                                vertical = CassyDimens.SpaceSm
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(CassyDimens.SpaceLg),
            verticalArrangement = Arrangement.spacedBy(CassyDimens.SpaceMd)
        ) {
            if (state.station != null) {
                KdsConnectionBanner(state = state.connection, onRefresh = viewModel::refresh)
            }
            state.loadError?.let { error ->
                CassyErrorBanner(
                    message = when (error) {
                        is KdsMessage.Res -> stringResource(error.id)
                        is KdsMessage.Server -> error.text
                    },
                    onRetry = if (state.station != null) viewModel::refresh else null
                )
            }
            if (state.station == null) return@Column
            if (state.isLoading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
            if (state.tickets.isEmpty()) {
                if (state.isLoading || state.loadError != null) return@Column
                CassyEmptyState(
                    icon = Icons.Rounded.SoupKitchen,
                    title = stringResource(R.string.kds_empty_title),
                    subtitle = stringResource(R.string.kds_empty_subtitle)
                )
                return@Column
            }
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val columns = listOf(
                    KdsTicketStatus.QUEUED to R.string.kds_column_queued,
                    KdsTicketStatus.PREPARING to R.string.kds_column_preparing,
                    KdsTicketStatus.READY to R.string.kds_column_ready
                )
                if (maxWidth < 840.dp) {
                    var selectedColumn by rememberSaveable { mutableIntStateOf(0) }
                    Column(verticalArrangement = Arrangement.spacedBy(CassyDimens.SpaceMd)) {
                        ScrollableTabRow(selectedTabIndex = selectedColumn, edgePadding = 0.dp) {
                            columns.forEachIndexed { index, (status, titleRes) ->
                                Tab(
                                    selected = selectedColumn == index,
                                    onClick = { selectedColumn = index },
                                    text = { Text(stringResource(R.string.kds_column_title, stringResource(titleRes), state.ticketsIn(status).size)) }
                                )
                            }
                        }
                        val (status, _) = columns[selectedColumn]
                        KdsColumn(
                            title = null, tickets = state.ticketsIn(status),
                            state = state, onBump = viewModel::bump, onRecall = viewModel::recall,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(CassyDimens.SpaceLg)
                    ) {
                        columns.forEach { (status, titleRes) ->
                            KdsColumn(
                                title = stringResource(titleRes), tickets = state.ticketsIn(status),
                                state = state, onBump = viewModel::bump, onRecall = viewModel::recall,
                                modifier = Modifier.weight(1f).fillMaxHeight()
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KdsColumn(
    title: String?,
    tickets: List<KdsTicket>,
    state: KdsUiState,
    onBump: (String) -> Unit,
    onRecall: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(CassyDimens.SpaceSm)
    ) {
        if (title != null) {
            Text(
                text = stringResource(R.string.kds_column_title, title, tickets.size),
                style = MaterialTheme.typography.titleLarge.merge(TextStyle(fontFeatureSettings = "tnum")),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        if (tickets.isEmpty()) {
            Text(
                text = stringResource(R.string.kds_empty_title),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            return@Column
        }
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(CassyDimens.SpaceMd)
        ) {
            items(tickets, key = { it.id }) { ticket ->
                KdsTicketCard(
                    ticket = ticket,
                    nowMillis = state.nowMillis,
                    serviceMode = state.serviceMode,
                    canBump = state.canBump,
                    isPending = ticket.id in state.pendingTicketIds,
                    onBump = { onBump(ticket.id) },
                    onRecall = { onRecall(ticket.id) }
                )
            }
        }
    }
}

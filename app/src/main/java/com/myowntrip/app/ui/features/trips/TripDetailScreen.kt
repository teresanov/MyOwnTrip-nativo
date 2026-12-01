package com.myowntrip.app.ui.features.trips

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.myowntrip.app.domain.model.Expense
import com.myowntrip.app.domain.model.Restaurant
import com.myowntrip.app.ui.features.expenses.expenseCategoryLabel
import com.myowntrip.app.ui.features.journal.spread.AlbumPageUi
import com.myowntrip.app.ui.features.journal.spread.JournalCaptureFabMenu
import com.myowntrip.app.ui.features.journal.spread.JournalCaptureHost
import com.myowntrip.app.ui.features.journal.spread.SpreadCaptureViewModel
import com.myowntrip.app.ui.features.restaurants.categoryLabel
import com.myowntrip.app.ui.features.restaurants.statusLabel
import com.myowntrip.app.ui.features.dayhub.WalletLinkDialog
import com.myowntrip.app.ui.features.packing.AddPackingItemDialog
import com.myowntrip.app.ui.features.packing.TripPackingTab
import com.myowntrip.app.ui.features.wallet.WalletScreen
import com.myowntrip.app.ui.features.wallet.previewWalletEntries
import com.myowntrip.app.ui.features.wallet.previewWalletTrip
import com.myowntrip.app.ui.theme.MOTIconButton
import com.myowntrip.app.ui.theme.MOTIcons
import com.myowntrip.app.ui.theme.MOTSpacing
import com.myowntrip.app.ui.theme.MOTTab
import com.myowntrip.app.ui.theme.MyOwnTripTheme
import java.util.Locale
import kotlinx.coroutines.launch

private val tripDetailTabs = listOf("Wallet", "Plan", "Diario", "Gastos", "Equipaje", "Sitios")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripDetailScreen(
  tripId: String,
  onBack: () -> Unit,
  onEditTrip: () -> Unit,
  onAddWallet: () -> Unit,
  onImportWallet: () -> Unit,
  onOpenJournalSketch: (dayId: String) -> Unit = {},
  onAddExpense: () -> Unit,
  onExpenseClick: (String) -> Unit = {},
  onAddRestaurant: () -> Unit,
  onWalletEntryClick: (String) -> Unit,
  onDayClick: (String) -> Unit,
  onDayMemoriesClick: (String) -> Unit = onDayClick,
  onJournalNoteClick: (String) -> Unit,
  onRestaurantClick: (String) -> Unit,
  onViewDocument: (source: String, title: String?) -> Unit = { _, _ -> },
  viewModel: TripDetailViewModel = hiltViewModel(),
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val packingState by viewModel.packingUiState.collectAsStateWithLifecycle()
  val captureViewModel: SpreadCaptureViewModel = hiltViewModel()
  var tabIndex by rememberSaveable {
    mutableIntStateOf(viewModel.initialTab.index)
  }
  var fabMenuExpanded by rememberSaveable { mutableStateOf(false) }
  var showAddPackingItem by remember { mutableStateOf(false) }
  val packingTabIndex = TripDetailTab.Packing.index
  var activeAlbumPage by remember { mutableStateOf<AlbumPageUi?>(null) }
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()
  val journalTabIndex = TripDetailTab.Journal.index

  BackHandler(fabMenuExpanded) { fabMenuExpanded = false }

  JournalCaptureHost(
    onPieceSaved = { fabMenuExpanded = false },
    activePage = activeAlbumPage,
    resolveTarget = viewModel::resolveCaptureTarget,
    captureViewModel = captureViewModel,
  )

  Scaffold(
    snackbarHost = { SnackbarHost(snackbarHostState) },
    topBar = {
      TopAppBar(
        title = {
          Text(
            text = state.trip?.name ?: "Viaje",
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        },
        navigationIcon = {
          MOTIconButton(onClick = onBack) {
            Icon(MOTIcons.ArrowBack, contentDescription = "Volver")
          }
        },
        actions = {
          MOTIconButton(onClick = onEditTrip) {
            Icon(MOTIcons.Edit, contentDescription = "Editar viaje")
          }
        },
      )
    },
    floatingActionButton = {
      when (tabIndex) {
        0 -> if (state.walletEntries.isNotEmpty()) {
          FloatingActionButton(
            onClick = onAddWallet,
            modifier = Modifier.semantics { contentDescription = "Añadir documento a Wallet" },
          ) { Icon(MOTIcons.Add, contentDescription = null) }
        }
        1 -> if (!state.isPastTrip) {
          FloatingActionButton(
            onClick = {
              val dayId = state.days.firstOrNull()?.id
              if (dayId != null) {
                onDayClick(dayId)
              } else {
                scope.launch {
                  snackbarHostState.showSnackbar("Este viaje aún no tiene días")
                }
              }
            },
            modifier = Modifier.semantics { contentDescription = "Añadir actividad al día" },
          ) { Icon(MOTIcons.Add, contentDescription = null) }
        }
        3 -> FloatingActionButton(
          onClick = onAddExpense,
          modifier = Modifier.semantics { contentDescription = "Añadir gasto" },
        ) { Icon(MOTIcons.Add, contentDescription = null) }
        packingTabIndex -> FloatingActionButton(
          onClick = { showAddPackingItem = true },
          modifier = Modifier.semantics { contentDescription = "Añadir a la lista de equipaje" },
        ) { Icon(MOTIcons.Add, contentDescription = null) }
        TripDetailTab.Restaurants.index -> FloatingActionButton(
          onClick = onAddRestaurant,
          modifier = Modifier.semantics { contentDescription = "Añadir sitio" },
        ) { Icon(MOTIcons.Add, contentDescription = null) }
        else -> {}
      }
    },
  ) { padding ->
    Box(modifier = Modifier.padding(padding).fillMaxSize()) {
    Column(modifier = Modifier.fillMaxSize()) {
      ScrollableTabRow(
        selectedTabIndex = tabIndex,
        edgePadding = MOTSpacing.none,
      ) {
        tripDetailTabs.forEachIndexed { index, title ->
          MOTTab(
            selected = tabIndex == index,
            onClick = { tabIndex = index },
            label = title,
          )
        }
      }
      when (tabIndex) {
        0 -> {
          val archiveEntry: (String) -> Unit = { entryId ->
            viewModel.archiveWalletEntry(entryId) { title ->
              scope.launch {
                val result = snackbarHostState.showSnackbar(
                  message = "«$title» archivado",
                  actionLabel = "Deshacer",
                  duration = SnackbarDuration.Short,
                )
                if (result == SnackbarResult.ActionPerformed) {
                  viewModel.unarchiveWalletEntry(entryId)
                }
              }
            }
          }
          val unarchiveEntry: (String) -> Unit = { entryId ->
            val title = state.walletEntries.find { it.id == entryId }?.title
            viewModel.unarchiveWalletEntry(entryId)
            scope.launch {
              val result = snackbarHostState.showSnackbar(
                message = if (title != null) "«$title» restaurado" else "Documento restaurado",
                actionLabel = "Deshacer",
                duration = SnackbarDuration.Short,
              )
              if (result == SnackbarResult.ActionPerformed) {
                viewModel.archiveWalletEntry(entryId) {}
              }
            }
          }
          WalletScreen(
            trip = state.trip,
            entries = state.walletEntries,
            planBlocks = state.planBlocks,
            days = state.days,
            filterPhase = state.walletFilterPhase,
            onFilterPhaseChange = viewModel::onWalletFilterPhaseChange,
            onAddEntry = onAddWallet,
            onImportEntry = onImportWallet,
            onLoadDebugSamples = viewModel::loadDebugWalletSamples,
            onEntryClick = onWalletEntryClick,
            onArchiveEntry = archiveEntry,
            onUnarchiveEntry = unarchiveEntry,
            // Sin diálogo: el documento desaparece al momento y el snackbar ofrece «Deshacer».
            // Se borra de verdad cuando el snackbar se cierra sin pulsarlo (también si se sale del viaje).
            onDeleteEntry = { entryId ->
              viewModel.deleteWalletEntry(entryId)
              scope.launch {
                var undone = false
                try {
                  undone = snackbarHostState.showSnackbar(
                    message = "Documento eliminado",
                    actionLabel = "Deshacer",
                    duration = SnackbarDuration.Short,
                  ) == SnackbarResult.ActionPerformed
                } finally {
                  if (undone) viewModel.undoDeleteWalletEntry(entryId) else viewModel.confirmDeleteWalletEntry(entryId)
                }
              }
            },
            embeddedInTrip = true,
            isPastTrip = state.isPastTrip,
          )
        }
        1 -> TripPlanTab(
          days = state.days,
          planBlocks = state.planBlocks,
          walletEntries = state.walletEntries,
          isPastTrip = state.isPastTrip,
          onDayClick = onDayClick,
          onDayMemoriesClick = onDayMemoriesClick,
          onViewWalletDocuments = { tabIndex = 0 },
          onLinkWallet = viewModel::showWalletLinkForBlock,
          onWalletEntryClick = onWalletEntryClick,
        )
        2 -> TripJournalTab(
          days = state.days,
          pages = state.journalPages,
          notes = state.journalNotes,
          onNoteClick = onJournalNoteClick,
          readOnly = false,
          onPersistTransform = viewModel::persistPieceTransform,
          onActivePageChange = { page ->
            activeAlbumPage = page
            captureViewModel.setActiveDay(page.day.id)
          },
        )
        3 -> ExpensesTab(
          expenses = state.expenses,
          onExpenseClick = onExpenseClick,
        )
        packingTabIndex -> TripPackingTab(
          stops = packingState.stops,
          selectedStopId = packingState.selectedStopId,
          rows = packingState.rows,
          onSelectStop = viewModel::selectPackingStop,
          onToggleItem = viewModel::togglePackingItem,
          onMarkAll = viewModel::setAllPackingChecked,
          onAddStop = viewModel::addTripStop,
        )
        TripDetailTab.Restaurants.index -> RestaurantsTab(
          restaurants = state.restaurants,
          onRestaurantClick = onRestaurantClick,
        )
      }
    }

      // El Diario se edita también en viajes pasados: el álbum se completa al volver a casa.
      if (tabIndex == journalTabIndex) {
        JournalCaptureFabMenu(
          expanded = fabMenuExpanded,
          onExpandedChange = { fabMenuExpanded = it },
          onPhoto = { fabMenuExpanded = false; captureViewModel.startPhotoCapture() },
          onText = { fabMenuExpanded = false; captureViewModel.startWriteCapture() },
          onAudio = { fabMenuExpanded = false; captureViewModel.startAudioCapture() },
          onSticker = { fabMenuExpanded = false; captureViewModel.startStickerCapture() },
          onSketch = {
            fabMenuExpanded = false
            activeAlbumPage?.day?.id?.let(onOpenJournalSketch)
          },
          modifier = Modifier.align(Alignment.BottomEnd),
        )
      }
    }
  }

  if (state.showWalletLinkDialog) {
    WalletLinkDialog(
      walletEntries = state.walletEntries.filter { !it.isArchived },
      selectedEntryId = state.pendingWalletEntryId,
      onSelectEntry = viewModel::onPendingWalletEntrySelected,
      onDismiss = viewModel::dismissWalletLinkDialog,
      onConfirm = viewModel::confirmWalletLink,
      onAddToWallet = {
        viewModel.dismissWalletLinkDialog()
        onAddWallet()
      },
    )
  }

  AddPackingItemDialog(
    visible = showAddPackingItem,
    onDismiss = { showAddPackingItem = false },
    onConfirm = { label ->
      showAddPackingItem = false
      viewModel.addPackingItem(label)
    },
  )
}

@Composable
private fun ExpensesTab(
  expenses: List<Expense>,
  onExpenseClick: (String) -> Unit,
) {
  if (expenses.isEmpty()) {
    BoxText("Aún no hay gastos.")
  } else {
    // Un total por moneda: sumar importes de monedas distintas daría una cifra sin sentido.
    val totalsByCurrency = expenses
      .groupBy { it.currency }
      .mapValues { (_, group) -> group.sumOf { it.amount } }
      .toList()
      .sortedByDescending { (_, amount) -> amount }
    LazyColumn(
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      item {
        Column(modifier = Modifier.padding(bottom = 8.dp)) {
          totalsByCurrency.forEach { (currency, amount) ->
            Text(
              "Total: ${String.format(Locale.getDefault(), "%.2f", amount)} $currency",
              style = MaterialTheme.typography.titleMedium,
            )
          }
        }
      }
      // Reservas (pagadas antes de salir, vienen de Wallet) vs gastos sobre el terreno.
      val bookings = expenses.filter { it.walletEntryId != null }
      val onTrip = expenses.filter { it.walletEntryId == null }
      if (bookings.isNotEmpty()) {
        item { ExpenseSectionHeader("Reservas") }
        items(bookings, key = { it.id }) { expense ->
          ExpenseCard(expense = expense, onClick = { onExpenseClick(expense.id) })
        }
        if (onTrip.isNotEmpty()) {
          item { ExpenseSectionHeader("En viaje") }
        }
      }
      items(onTrip, key = { it.id }) { expense ->
        ExpenseCard(expense = expense, onClick = { onExpenseClick(expense.id) })
      }
    }
  }
}

@Composable
private fun ExpenseSectionHeader(title: String) {
  Text(
    title,
    style = MaterialTheme.typography.labelLarge,
    color = MaterialTheme.colorScheme.tertiary,
    modifier = Modifier.padding(top = 4.dp),
  )
}

@Composable
private fun ExpenseCard(expense: Expense, onClick: () -> Unit) {
  Card(
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClick),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(expense.concept, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
        if (expense.walletEntryId != null) {
          Icon(
            MOTIcons.AccountBalanceWallet,
            contentDescription = "Viene de una reserva de Wallet",
            modifier = Modifier.size(20.dp),
            tint = MaterialTheme.colorScheme.tertiary,
          )
        }
        if (expense.receiptUri != null) {
          Icon(
            MOTIcons.Receipt,
            contentDescription = "Tiene ticket adjunto",
            modifier = Modifier.size(20.dp),
            tint = MaterialTheme.colorScheme.tertiary,
          )
        }
      }
      Text(
        "${expense.amount} ${expense.currency} · ${expenseCategoryLabel(expense.category)}",
        style = MaterialTheme.typography.bodyMedium,
      )
    }
  }
}

@Composable
private fun RestaurantsTab(
  restaurants: List<Restaurant>,
  onRestaurantClick: (String) -> Unit,
) {
  if (restaurants.isEmpty()) {
    EmptyPlacesState()
  } else {
    LazyColumn(
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      items(restaurants, key = { it.id }) { restaurant ->
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .clickable { onRestaurantClick(restaurant.id) },
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Text(
              categoryLabel(restaurant.category),
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.tertiary,
            )
            Text(restaurant.name, style = MaterialTheme.typography.titleSmall)
            Text(
              statusLabel(restaurant.status),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun BoxText(message: String) {
  Column(
    modifier = Modifier.fillMaxSize().padding(24.dp),
    verticalArrangement = Arrangement.Center,
  ) {
    Text(message, style = MaterialTheme.typography.bodyLarge)
  }
}

@Composable
private fun EmptyPlacesState() {
  Column(
    modifier = Modifier.fillMaxSize().padding(24.dp),
    verticalArrangement = Arrangement.Center,
  ) {
    Text("Aún no hay sitios guardados.", style = MaterialTheme.typography.bodyLarge)
    Text(
      "Añádelos a mano, o compártelos aquí desde Google Maps.",
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.padding(top = 4.dp),
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(
  name = "cap 1 · Trip detail · tab Wallet pasado",
  showBackground = true,
  widthDp = 360,
  heightDp = 800,
)
@Composable
fun TripDetailWalletTabPreview() {
  MyOwnTripTheme {
    Scaffold(
      topBar = {
        TopAppBar(
          title = {
            Text(
              text = previewWalletTrip.name,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          },
          navigationIcon = {
            MOTIconButton(onClick = {}) {
              Icon(
                MOTIcons.ArrowBack,
                contentDescription = "Volver",
              )
            }
          },
        )
      },
    ) { padding ->
      Column(modifier = Modifier.padding(padding).fillMaxSize()) {
        ScrollableTabRow(
          selectedTabIndex = 0,
          edgePadding = MOTSpacing.none,
        ) {
          tripDetailTabs.forEachIndexed { index, title ->
            MOTTab(
              selected = index == 0,
              onClick = {},
              label = title,
            )
          }
        }
        WalletScreen(
          trip = previewWalletTrip,
          entries = previewWalletEntries,
          onAddEntry = {},
          onImportEntry = {},
          onEntryClick = {},
          onDeleteEntry = {},
          embeddedInTrip = true,
          isPastTrip = true,
        )
      }
    }
  }
}

package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AlertNotification
import com.example.data.BrazilianCouponCatalog
import com.example.data.CouponAlertRule
import com.example.data.CupomAlertaRepository
import com.example.data.DiscountType
import com.example.data.LiveCoupon
import com.example.data.SavedCoupon
import com.example.data.StoreBrand
import com.example.data.UserProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class AppTab {
    HOME, SEARCH, ALERTS, SAVED, PROFILE
}

enum class CouponSortOrder(val label: String) {
    RECENT("Mais Recentes"),
    HIGHEST_SAVINGS("Maior Desconto"),
    HIGHEST_SUCCESS("Maior Taxa de Sucesso")
}

sealed interface QuickFilterChip {
    data object All : QuickFilterChip
    data object MyAlerts : QuickFilterChip
    data class Store(val brand: StoreBrand) : QuickFilterChip
}

data class AdvancedFilters(
    val category: String = "Todas",
    val urgentOnly: Boolean = false,
    val sortOrder: CouponSortOrder = CouponSortOrder.RECENT
) {
    val activeCount: Int
        get() = (if (category != "Todas") 1 else 0) +
            (if (urgentOnly) 1 else 0) +
            (if (sortOrder != CouponSortOrder.RECENT) 1 else 0)
}

class CupomAlertaViewModel(
    private val repository: CupomAlertaRepository,
    private val currentUserId: String,
    initialDisplayName: String?,
    initialEmail: String?
) : ViewModel() {

    val userProfileState: StateFlow<UiState<UserProfile?>> = repository.observeUserProfile(currentUserId)
        .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
        .catch { error -> handleStreamError("profile", error) { emit(it) } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val alertsState: StateFlow<UiState<List<CouponAlertRule>>> = repository.observeAlerts(currentUserId)
        .map<List<CouponAlertRule>, UiState<List<CouponAlertRule>>> { UiState.Success(it) }
        .catch { error -> handleStreamError("alerts", error) { emit(it) } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val savedCouponsState: StateFlow<UiState<List<SavedCoupon>>> = repository.observeSavedCoupons(currentUserId)
        .map<List<SavedCoupon>, UiState<List<SavedCoupon>>> { UiState.Success(it) }
        .catch { error -> handleStreamError("savedCoupons", error) { emit(it) } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val notificationsState: StateFlow<UiState<List<AlertNotification>>> = repository.observeNotifications(currentUserId)
        .map<List<AlertNotification>, UiState<List<AlertNotification>>> { UiState.Success(it) }
        .catch { error -> handleStreamError("notifications", error) { emit(it) } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    private val _selectedTab = MutableStateFlow(AppTab.HOME)
    val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedChip = MutableStateFlow<QuickFilterChip>(QuickFilterChip.All)
    val selectedChip: StateFlow<QuickFilterChip> = _selectedChip.asStateFlow()

    private val _advancedFilters = MutableStateFlow(AdvancedFilters())
    val advancedFilters: StateFlow<AdvancedFilters> = _advancedFilters.asStateFlow()

    private val _liveCoupons = MutableStateFlow(BrazilianCouponCatalog.initialCoupons)
    val liveCoupons: StateFlow<List<LiveCoupon>> = _liveCoupons.asStateFlow()

    private val _isScanningRadar = MutableStateFlow(false)
    val isScanningRadar: StateFlow<Boolean> = _isScanningRadar.asStateFlow()

    private val _lastUpdatedLabel = MutableStateFlow("Atualizado agora")
    val lastUpdatedLabel: StateFlow<String> = _lastUpdatedLabel.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    private var discoveryCursor = 0

    init {
        viewModelScope.launch {
            repository.ensureUserBootstrapped(initialDisplayName, initialEmail)
        }
    }

    private suspend fun <T> handleStreamError(
        streamName: String,
        error: Throwable,
        emitError: suspend (UiState<T>) -> Unit
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing $streamName", rootError)
        emitError(UiState.Error(rootError.localizedMessage ?: "Erro ao sincronizar $streamName"))
    }

    fun selectTab(tab: AppTab) {
        _selectedTab.value = tab
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectQuickChip(chip: QuickFilterChip) {
        _selectedChip.value = if (_selectedChip.value == chip && chip != QuickFilterChip.All) {
            QuickFilterChip.All
        } else {
            chip
        }
    }

    fun updateAdvancedFilters(filters: AdvancedFilters) {
        _advancedFilters.value = filters
    }

    fun resetFilters() {
        _searchQuery.value = ""
        _selectedChip.value = QuickFilterChip.All
        _advancedFilters.value = AdvancedFilters()
    }

    fun computeFilteredCoupons(
        coupons: List<LiveCoupon>,
        alerts: List<CouponAlertRule>,
        query: String,
        chip: QuickFilterChip,
        filters: AdvancedFilters
    ): List<LiveCoupon> {
        val q = query.trim()
        val activeRules = alerts.filter { it.active }

        val filtered = coupons.filter { coupon ->
            val matchesQuery = q.isEmpty() ||
                coupon.store.displayName.contains(q, ignoreCase = true) ||
                coupon.code.contains(q, ignoreCase = true) ||
                coupon.fullTitle.contains(q, ignoreCase = true) ||
                coupon.category.contains(q, ignoreCase = true) ||
                coupon.conditionText.contains(q, ignoreCase = true) ||
                coupon.tags.any { it.contains(q, ignoreCase = true) }

            val matchesChip = when (chip) {
                QuickFilterChip.All -> true
                QuickFilterChip.MyAlerts -> activeRules.isEmpty() ||
                    activeRules.any { BrazilianCouponCatalog.matchesAlertRule(coupon, it) }
                is QuickFilterChip.Store -> coupon.store == chip.brand
            }

            val matchesCategory = filters.category == "Todas" ||
                coupon.category.equals(filters.category, ignoreCase = true)

            val matchesUrgent = !filters.urgentOnly || coupon.urgent

            matchesQuery && matchesChip && matchesCategory && matchesUrgent
        }

        return when (filters.sortOrder) {
            CouponSortOrder.RECENT -> filtered.sortedBy { it.notifiedMinutesAgo }
            CouponSortOrder.HIGHEST_SAVINGS -> filtered.sortedByDescending { it.estimatedBrlSavings }
            CouponSortOrder.HIGHEST_SUCCESS -> filtered.sortedByDescending { it.successRate }
        }
    }

    fun scanLiveRadar(onNewMatchedAlert: (LiveCoupon, String) -> Unit) {
        if (_isScanningRadar.value) return
        viewModelScope.launch {
            _isScanningRadar.value = true
            try {
                val pool = BrazilianCouponCatalog.liveDiscoveryPool
                val candidate = pool[discoveryCursor % pool.size]
                discoveryCursor += 1

                val existingList = _liveCoupons.value
                val freshCoupon = candidate.copy(
                    id = "${candidate.id}_v$discoveryCursor",
                    notifiedMinutesAgo = 1
                )

                val alreadyHasCode = existingList.any { it.code == candidate.code }
                if (!alreadyHasCode) {
                    _liveCoupons.update { current -> listOf(freshCoupon) + current }
                } else {
                    _liveCoupons.update { current ->
                        current.map {
                            if (it.code == candidate.code) it.copy(notifiedMinutesAgo = 1) else it
                        }
                    }
                }
                _lastUpdatedLabel.value = "Atualizado agora"

                val alerts = (alertsState.value as? UiState.Success)?.data.orEmpty()
                val matchedRule = alerts.firstOrNull {
                    BrazilianCouponCatalog.matchesAlertRule(freshCoupon, it)
                }
                val ruleTitle = matchedRule?.title ?: freshCoupon.store.displayName

                val profile = (userProfileState.value as? UiState.Success)?.data
                val shouldNotify = (profile?.pushEnabled ?: true) &&
                    (!(profile?.urgentOnly ?: false) || freshCoupon.urgent)

                repository.addLiveNotification(freshCoupon, ruleTitle)
                if (shouldNotify) {
                    onNewMatchedAlert(freshCoupon, ruleTitle)
                }
                _snackbarEvents.tryEmit("Radar ao vivo: cupom ${freshCoupon.code} (${freshCoupon.store.displayName}) encontrado!")
            } finally {
                _isScanningRadar.value = false
            }
        }
    }

    fun createAlertRule(
        title: String,
        store: String,
        category: String,
        keyword: String?,
        minDiscountValue: Double,
        discountType: DiscountType
    ) {
        viewModelScope.launch {
            val result = repository.createAlertRule(
                title = title,
                store = store,
                category = category,
                keyword = keyword,
                minDiscountValue = minDiscountValue,
                discountType = discountType
            )
            result.onSuccess {
                _snackbarEvents.tryEmit("Alerta \"$title\" ativado no radar!")
            }.onFailure { err ->
                _snackbarEvents.tryEmit(err.localizedMessage ?: "Não foi possível salvar o alerta.")
            }
        }
    }

    fun toggleAlertRule(alertId: String, active: Boolean) {
        viewModelScope.launch {
            repository.toggleAlertRule(alertId, active).onFailure {
                _snackbarEvents.tryEmit("Falha ao atualizar status do alerta.")
            }
        }
    }

    fun deleteAlertRule(alertId: String) {
        viewModelScope.launch {
            repository.deleteAlertRule(alertId)
                .onSuccess { _snackbarEvents.tryEmit("Alerta removido.") }
                .onFailure { _snackbarEvents.tryEmit("Não foi possível excluir o alerta.") }
        }
    }

    fun toggleSaveCoupon(coupon: LiveCoupon, currentlySaved: Boolean) {
        viewModelScope.launch {
            repository.toggleSaveCoupon(coupon, currentlySaved)
                .onSuccess { savedNow ->
                    _snackbarEvents.tryEmit(
                        if (savedNow) "Cupom ${coupon.code} salvo!" else "Cupom removido dos salvos."
                    )
                }
                .onFailure {
                    _snackbarEvents.tryEmit("Erro ao atualizar cupons salvos.")
                }
        }
    }

    fun removeSavedCoupon(savedDocId: String) {
        viewModelScope.launch {
            repository.removeSavedCouponById(savedDocId)
                .onSuccess { _snackbarEvents.tryEmit("Cupom removido dos salvos.") }
                .onFailure { _snackbarEvents.tryEmit("Erro ao remover cupom salvo.") }
        }
    }

    fun onCouponCopied(code: String, estimatedSavingsBrl: Double) {
        _snackbarEvents.tryEmit("Cupom $code copiado para a área de transferência!")
        viewModelScope.launch {
            repository.recordCouponCopied(estimatedSavingsBrl)
        }
    }

    fun markNotificationRead(notificationId: String) {
        viewModelScope.launch {
            repository.markNotificationRead(notificationId)
        }
    }

    fun markAllNotificationsRead(notifications: List<AlertNotification>) {
        val unreadIds = notifications.filter { !it.read && it.id.isNotBlank() }.map { it.id }
        if (unreadIds.isEmpty()) return
        viewModelScope.launch {
            repository.markAllNotificationsRead(unreadIds)
                .onSuccess { _snackbarEvents.tryEmit("Todas as notificações marcadas como lidas.") }
        }
    }

    fun deleteNotification(notificationId: String) {
        viewModelScope.launch {
            repository.deleteNotification(notificationId)
        }
    }

    fun updateNotificationPreferences(pushEnabled: Boolean, urgentOnly: Boolean) {
        viewModelScope.launch {
            repository.updateNotificationPreferences(pushEnabled, urgentOnly)
                .onSuccess { _snackbarEvents.tryEmit("Preferências de notificação atualizadas.") }
                .onFailure { _snackbarEvents.tryEmit("Erro ao salvar preferências.") }
        }
    }

    private companion object {
        const val TAG = "CupomAlertaVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}

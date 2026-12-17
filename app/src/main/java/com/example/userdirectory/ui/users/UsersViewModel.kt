package com.example.userdirectory.ui.users

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.userdirectory.data.repository.DataException
import com.example.userdirectory.data.repository.UserRepository
import com.example.userdirectory.domain.User
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val SEARCH_DEBOUNCE_MS = 400L

private data class RefreshState(val running: Boolean = false, val error: String? = null)

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class UsersViewModel(private val repository: UserRepository) : ViewModel() {

    // Teks di kolom search: langsung berubah agar ketikan tidak terasa lag.
    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val selectedCompany = MutableStateFlow<String?>(null)
    private val refreshState = MutableStateFlow(RefreshState(running = true))
    private var refreshJob: Job? = null

    // Query yang dipakai untuk memfilter: menunggu user berhenti mengetik.
    private val searchQuery = _query
        .debounce { if (it.isBlank()) 0L else SEARCH_DEBOUNCE_MS }
        .map { it.trim() }
        .distinctUntilChanged()

    val uiState: StateFlow<UsersUiState> = combine(
        repository.observeUsers(),
        searchQuery,
        selectedCompany,
        refreshState,
    ) { users, query, company, refresh ->
        UsersUiState(
            content = buildContent(users, query, company, refresh),
            companies = users.orEmpty().map { it.company }.distinct().sorted(),
            selectedCompany = company,
            isRefreshing = refresh.running,
            errorMessage = refresh.error,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UsersUiState(isRefreshing = true),
    )

    /** Data satu user untuk layar detail, tidak terpengaruh search/filter. */
    fun observeUser(id: Int) = repository.observeUsers()
        .map { users -> users?.firstOrNull { it.id == id } }

    init {
        refresh()
    }

    fun onQueryChange(value: String) {
        _query.value = value
    }

    fun onCompanySelected(company: String?) {
        selectedCompany.value = company
    }

    fun refresh() {
        if (refreshJob?.isActive == true) return // cegah request ganda
        refreshJob = viewModelScope.launch {
            refreshState.value = RefreshState(running = true)
            // Hanya DataException yang ditangkap, jadi CancellationException tetap diteruskan.
            refreshState.value = try {
                repository.refreshUsers()
                RefreshState()
            } catch (e: DataException) {
                RefreshState(error = e.message)
            }
        }
    }

    private fun buildContent(
        users: List<User>?,
        query: String,
        company: String?,
        refresh: RefreshState,
    ): UsersContent {
        if (users == null) {
            return refresh.error?.let { UsersContent.Error(it) } ?: UsersContent.Loading
        }
        val filtered = users.filter { user ->
            val matchesQuery = query.isEmpty() ||
                user.name.contains(query, ignoreCase = true) ||
                user.email.contains(query, ignoreCase = true)
            matchesQuery && (company == null || user.company == company)
        }
        return if (filtered.isEmpty()) UsersContent.Empty else UsersContent.Success(filtered)
    }
}

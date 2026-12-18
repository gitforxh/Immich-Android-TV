package nl.giejay.android.tv.immich.years

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class YearsUiState(
    val isLoading: Boolean = true,
    val years: List<YearSummary> = emptyList(),
    val errorMessage: String? = null,
)

@HiltViewModel
class YearsViewModel @Inject constructor(
    private val repository: YearsRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(YearsUiState())
    val uiState: StateFlow<YearsUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
        viewModelScope.launch {
            repository.loadYears().fold(
                ifLeft = { error ->
                    _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = error)
                },
                ifRight = { years ->
                    _uiState.value = _uiState.value.copy(isLoading = false, years = years)
                },
            )
        }
    }
}

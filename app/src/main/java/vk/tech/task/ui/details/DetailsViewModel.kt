package vk.tech.task.ui.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import vk.tech.task.domain.repo.FavoritesRepo
import vk.tech.task.domain.repo.NetworkRepo
import vk.tech.task.util.runSuspendCatching

class DetailsViewModel @AssistedInject constructor(
    @Assisted private val productId: Long,
    private val networkRepo: NetworkRepo,
    private val favoritesRepo: FavoritesRepo,
) : ViewModel() {

    private val _state = MutableStateFlow<DetailsScreenUiState>(DetailsScreenUiState.Loading)
    val state: StateFlow<DetailsScreenUiState> = _state

    init {
        observeFavorite(productId = productId)
        init(productId = productId)
    }

    fun obtainEvent(event: DetailsScreenUiEvent) {
        when (event) {
            is DetailsScreenUiEvent.ShowNewImage -> showNewItem(event.itemIndex)
            is DetailsScreenUiEvent.ToggleFavorite -> toggleFavorite(productId = productId)
            is DetailsScreenUiEvent.Reload -> init(productId = productId)
        }
    }

    private fun showNewItem(itemIndex: Int) {
        when (val currentState = _state.value) {
            is DetailsScreenUiState.Content -> {
                _state.value = currentState.copy(showImageItem = itemIndex)
            }

            is DetailsScreenUiState.Error -> {}
            is DetailsScreenUiState.Loading -> {}
        }
    }

    private fun observeFavorite(productId: Long) {
        viewModelScope.launch {
            favoritesRepo.observeFavoriteIds().collect { ids ->
                when (val currentState = _state.value) {
                    is DetailsScreenUiState.Content -> {
                        _state.value = currentState.copy(isFavorite = productId in ids)
                    }

                    is DetailsScreenUiState.Error -> {}
                    is DetailsScreenUiState.Loading -> {}
                }
            }
        }
    }

    private fun toggleFavorite(productId: Long) {
        viewModelScope.launch {
            favoritesRepo.toggleFavorite(productId)
        }
    }

    private fun init(productId: Long) {
        viewModelScope.launch {
            runSuspendCatching(
                action = {
                    networkRepo.getProductById(productId = productId) to
                        favoritesRepo.observeFavoriteIds().first()
                },
                onSuccess = { (productModel, ids) ->
                    _state.value = DetailsScreenUiState.Content(
                        item = productModel,
                        showImageItem = if (productModel.imagesList.isEmpty()) null else 0,
                        isFavorite = productId in ids
                    )
                },
                onError = { _state.value = DetailsScreenUiState.Error }
            )
        }
    }

    @AssistedFactory
    fun interface Factory {
        fun create(productId: Long): DetailsViewModel
    }
}
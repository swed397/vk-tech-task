package vk.tech.task.ui.details

sealed interface DetailsScreenUiEvent {
    data class ShowNewImage(val itemIndex: Int) : DetailsScreenUiEvent
    data object ToggleFavorite : DetailsScreenUiEvent
    data object Reload: DetailsScreenUiEvent
}
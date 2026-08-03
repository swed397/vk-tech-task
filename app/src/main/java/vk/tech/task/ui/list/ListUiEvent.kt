package vk.tech.task.ui.list

sealed interface ListUiEvent {
    data object AddPageInData : ListUiEvent
    data class SearchByQuery(val query: String) : ListUiEvent
    data class NavigateToProductDetails(val productId: Long) : ListUiEvent
    data class SelectCategory(val category: String) : ListUiEvent
    data class ToggleFavorite(val productId: Long) : ListUiEvent
    data object Reload: ListUiEvent
}
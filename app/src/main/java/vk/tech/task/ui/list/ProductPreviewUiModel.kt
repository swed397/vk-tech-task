package vk.tech.task.ui.list

data class ProductPreviewUiModel(
    val id: Long,
    val title: String,
    val category: String,
    val imgUrl: String,
    val isFavorite: Boolean = false,
)

data class ChipsUiModel(val name: String, val selected: Boolean)

package vk.tech.task.ui.list

import vk.tech.task.domain.model.ProductModel
import javax.inject.Inject

class ListUiMapper @Inject constructor() {
    operator fun invoke(
        data: List<ProductModel>,
        favoriteIds: Set<Long> = emptySet(),
    ): List<ProductPreviewUiModel> =
        data.map {
            ProductPreviewUiModel(
                id = it.id,
                title = it.title,
                category = it.category,
                imgUrl = it.imgUrl,
                isFavorite = it.id in favoriteIds
            )
        }
}
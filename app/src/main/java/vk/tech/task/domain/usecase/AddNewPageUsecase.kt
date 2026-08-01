package vk.tech.task.domain.usecase

import vk.tech.task.domain.model.ProductModel
import vk.tech.task.domain.repo.NetworkRepo
import vk.tech.task.ui.list.ProductPreviewUiModel
import javax.inject.Inject

class AddNewPageUsecase @Inject constructor() {

    suspend operator fun invoke(
        repo: NetworkRepo,
        items: List<ProductPreviewUiModel>,
        query: String,
        selectedCategory: String?,
    ): List<ProductModel> {
        val data = if (query.isEmpty()) {
            repo.getNewPage(skipValue = items.size.toLong())
        } else {
            repo.getNewPage(
                skipValue = items.size.toLong(),
                query = query
            )
        }
        return if (!selectedCategory.isNullOrEmpty()) {
            data.filter { it.category.contains(selectedCategory) }
        } else {
            data
        }
    }
}
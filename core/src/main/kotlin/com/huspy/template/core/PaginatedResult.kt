package com.huspy.template.core

import org.springframework.data.domain.Page

data class PaginatedResult<T>(
    val data: List<T>,
    val metadata: PaginationMetadata,
) {
    inline fun <R> map(transform: (T) -> R): PaginatedResult<R> =
        PaginatedResult(
            data = this.data.map(transform),
            metadata = this.metadata,
        )

    companion object {
        fun <T : Any> fromPage(page: Page<T>): PaginatedResult<T> {
            val data = page.toList()
            return PaginatedResult(
                data = data,
                metadata =
                    PaginationMetadata(
                        currentPage = page.number,
                        currentPageSize = data.size,
                        pageSize = page.size,
                        totalCount = page.totalElements,
                        totalPages = page.totalPages,
                        hasNext = page.hasNext(),
                        hasPrevious = page.hasPrevious(),
                    ),
            )
        }
    }

    data class PaginationMetadata(
        val currentPage: Int,
        val currentPageSize: Int,
        val pageSize: Int,
        val totalCount: Long,
        val totalPages: Int,
        val hasNext: Boolean,
        val hasPrevious: Boolean,
    )
}

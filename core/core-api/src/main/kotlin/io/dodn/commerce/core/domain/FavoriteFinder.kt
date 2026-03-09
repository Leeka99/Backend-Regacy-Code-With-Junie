package io.dodn.commerce.core.domain

import io.dodn.commerce.core.enums.EntityStatus
import io.dodn.commerce.storage.db.core.FavoriteRepository
import org.springframework.stereotype.Component
import java.time.LocalDateTime

@Component
class FavoriteFinder(
    private val favoriteRepository: FavoriteRepository,
) {
    fun countRecentFavoritesByProductIds(
        productIds: List<Long>,
        days: Long,
    ): Map<Long, Long> {
        if (productIds.isEmpty()) return emptyMap()

        val fromDate = LocalDateTime.now().minusDays(days)
        val results = favoriteRepository.countRecentFavoritesByProductIds(
            productIds,
            EntityStatus.ACTIVE,
            fromDate,
        )

        return results.associate { it.productId to it.count }
    }
}


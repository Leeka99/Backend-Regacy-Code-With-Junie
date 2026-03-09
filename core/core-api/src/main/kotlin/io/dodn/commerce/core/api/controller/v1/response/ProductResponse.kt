package io.dodn.commerce.core.api.controller.v1.response

import io.dodn.commerce.core.domain.Product
import java.math.BigDecimal

data class ProductResponse(
    val name: String,
    val thumbnailUrl: String,
    val description: String,
    val shortDescription: String,
    val costPrice: BigDecimal,
    val salesPrice: BigDecimal,
    val discountedPrice: BigDecimal,
    val favoriteCountLast60Days: Long,
    val orderCountLast30Days: Long,
) {
    companion object {
        fun of(
            products: List<Product>,
            favoriteCountsLast60Days: Map<Long, Long>,
            orderCountsLast30Days: Map<Long, Long>,
        ): List<ProductResponse> {
            return products.map {
                ProductResponse(
                    name = it.name,
                    thumbnailUrl = it.thumbnailUrl,
                    description = it.description,
                    shortDescription = it.shortDescription,
                    costPrice = it.price.costPrice,
                    salesPrice = it.price.salesPrice,
                    discountedPrice = it.price.discountedPrice,
                    favoriteCountLast60Days = favoriteCountsLast60Days[it.id] ?: 0L,
                    orderCountLast30Days = orderCountsLast30Days[it.id] ?: 0L,
                )
            }
        }
    }
}

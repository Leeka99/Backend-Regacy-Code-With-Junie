package io.dodn.commerce.core.api.assembler

import io.dodn.commerce.core.api.controller.v1.response.ProductDetailResponse
import io.dodn.commerce.core.api.controller.v1.response.ProductResponse
import io.dodn.commerce.core.domain.CouponService
import io.dodn.commerce.core.domain.FavoriteFinder
import io.dodn.commerce.core.domain.OrderFinder
import io.dodn.commerce.core.domain.ProductSectionService
import io.dodn.commerce.core.domain.ProductService
import io.dodn.commerce.core.domain.ReviewService
import io.dodn.commerce.core.domain.ReviewTarget
import io.dodn.commerce.core.enums.ReviewTargetType
import io.dodn.commerce.core.support.OffsetLimit
import io.dodn.commerce.core.support.response.PageResponse
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component

@Component
class ProductAssembler(
    private val productService: ProductService,
    private val productSectionService: ProductSectionService,
    private val reviewService: ReviewService,
    private val couponService: CouponService,
    private val favoriteFinder: FavoriteFinder,
    private val orderFinder: OrderFinder,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    fun assembleProducts(categoryId: Long, offsetLimit: OffsetLimit): PageResponse<ProductResponse> {
        log.debug(
            "상품 목록 정보 조합 시작: categoryId={}, offset={}, limit={}",
            categoryId,
            offsetLimit.offset,
            offsetLimit.limit,
        )

        val result = productService.findProducts(categoryId, offsetLimit)
        val productIds = result.content.map { it.id }

        val favoriteCountsLast60Days = favoriteFinder.countRecentFavoritesByProductIds(
            productIds = productIds,
            days = 60,
        )
        val orderCountsLast30Days = orderFinder.countRecentPaidOrdersByProductIds(
            productIds = productIds,
            days = 30,
        )

        log.debug("상품 목록 정보 조합 완료: categoryId={}, size={}, hasNext={}", categoryId, result.content.size, result.hasNext)
        return PageResponse(
            ProductResponse.of(
                products = result.content,
                favoriteCountsLast60Days = favoriteCountsLast60Days,
                orderCountsLast30Days = orderCountsLast30Days,
            ),
            result.hasNext,
        )
    }

    fun assembleProductDetail(productId: Long): ProductDetailResponse {
        log.debug("상품 상세 정보 조합 시작: productId={}", productId)
        
        val product = productService.findProduct(productId)
        val sections = productSectionService.findSections(productId)
        val rateSummary = reviewService.findRateSummary(ReviewTarget(ReviewTargetType.PRODUCT, productId))
        val coupons = couponService.getCouponsForProducts(listOf(productId))
        
        log.debug("상품 상세 정보 조합 완료: productId={}", productId)
        return ProductDetailResponse(product, sections, rateSummary, coupons)
    }
}
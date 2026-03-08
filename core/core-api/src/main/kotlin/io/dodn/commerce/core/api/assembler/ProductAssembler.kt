package io.dodn.commerce.core.api.assembler

import io.dodn.commerce.core.api.controller.v1.response.ProductDetailResponse
import io.dodn.commerce.core.domain.CouponService
import io.dodn.commerce.core.domain.ProductSectionService
import io.dodn.commerce.core.domain.ProductService
import io.dodn.commerce.core.domain.ReviewService
import io.dodn.commerce.core.domain.ReviewTarget
import io.dodn.commerce.core.enums.ReviewTargetType
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component

@Component
class ProductAssembler(
    private val productService: ProductService,
    private val productSectionService: ProductSectionService,
    private val reviewService: ReviewService,
    private val couponService: CouponService,
) {
    private val log = LoggerFactory.getLogger(javaClass)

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
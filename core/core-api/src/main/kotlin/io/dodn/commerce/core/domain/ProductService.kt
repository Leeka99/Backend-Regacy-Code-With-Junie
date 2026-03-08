package io.dodn.commerce.core.domain

import io.dodn.commerce.core.support.OffsetLimit
import io.dodn.commerce.core.support.Page
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

@Service
class ProductService(
    private val productFinder: ProductFinder,
) {
    private val log = LoggerFactory.getLogger(javaClass)
    fun findProducts(categoryId: Long, offsetLimit: OffsetLimit): Page<Product> {
        log.debug("상품 목록 조회: categoryId={}, offset={}, limit={}", categoryId, offsetLimit.offset, offsetLimit.limit)
        return productFinder.findByCategory(categoryId, offsetLimit)
    }

    fun findProduct(productId: Long): Product {
        log.debug("상품 상세 조회: productId={}", productId)
        return productFinder.find(productId)
    }
}

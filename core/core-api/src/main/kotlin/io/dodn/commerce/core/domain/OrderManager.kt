package io.dodn.commerce.core.domain

import io.dodn.commerce.core.enums.EntityStatus
import io.dodn.commerce.core.enums.OrderState
import io.dodn.commerce.core.support.error.CoreException
import io.dodn.commerce.core.support.error.ErrorType
import io.dodn.commerce.storage.db.core.OrderEntity
import io.dodn.commerce.storage.db.core.OrderItemEntity
import io.dodn.commerce.storage.db.core.OrderItemRepository
import io.dodn.commerce.storage.db.core.OrderRepository
import io.dodn.commerce.storage.db.core.ProductEntity
import io.dodn.commerce.storage.db.core.ProductRepository
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal

@Component
class OrderManager(
    private val orderKeyGenerator: OrderKeyGenerator,
    private val orderRepository: OrderRepository,
    private val orderItemRepository: OrderItemRepository,
    private val productRepository: ProductRepository,
) {
    @Transactional
    fun create(user: User, newOrder: NewOrder): String {
        val orderProductIds = newOrder.items.map { it.productId }.toSet()
        val productMap = productRepository.findByIdInAndStatus(orderProductIds, EntityStatus.ACTIVE)
            .associateBy { it.id }

        validateProducts(productMap, orderProductIds)

        val order = createOrderEntity(user, newOrder, productMap)
        val savedOrder = orderRepository.save(order)

        createOrderItems(savedOrder.id, newOrder, productMap)

        return savedOrder.orderKey
    }

    private fun validateProducts(productMap: Map<Long, ProductEntity>, orderProductIds: Set<Long>) {
        if (productMap.isEmpty()) throw CoreException(ErrorType.NOT_FOUND_DATA)
        if (productMap.keys != orderProductIds) throw CoreException(ErrorType.PRODUCT_MISMATCH_IN_ORDER)
    }

    private fun createOrderEntity(user: User, newOrder: NewOrder, productMap: Map<Long, ProductEntity>): OrderEntity {
        return OrderEntity(
            userId = user.id,
            orderKey = orderKeyGenerator.generate(),
            name = generateOrderName(newOrder, productMap),
            totalPrice = calculateTotalPrice(newOrder, productMap),
            state = OrderState.CREATED,
        )
    }

    private fun generateOrderName(newOrder: NewOrder, productMap: Map<Long, ProductEntity>): String {
        val firstItem = newOrder.items.first()
        val firstProduct = productMap[firstItem.productId]!!

        return if (newOrder.items.size > 1) {
            "${firstProduct.name} 외 ${newOrder.items.size - 1}개"
        } else {
            firstProduct.name
        }
    }

    private fun calculateTotalPrice(newOrder: NewOrder, productMap: Map<Long, ProductEntity>): BigDecimal {
        return newOrder.items.sumOf { item ->
            val product = productMap[item.productId]!!
            product.discountedPrice.multiply(BigDecimal.valueOf(item.quantity))
        }
    }

    private fun createOrderItems(orderId: Long, newOrder: NewOrder, productMap: Map<Long, ProductEntity>) {
        val orderItems = newOrder.items.map { item ->
            val product = productMap[item.productId]!!
            createOrderItemEntity(orderId, item, product)
        }
        orderItemRepository.saveAll(orderItems)
    }

    private fun createOrderItemEntity(orderId: Long, item: NewOrderItem, product: ProductEntity): OrderItemEntity {
        return OrderItemEntity(
            orderId = orderId,
            productId = product.id,
            productName = product.name,
            thumbnailUrl = product.thumbnailUrl,
            shortDescription = product.shortDescription,
            quantity = item.quantity,
            unitPrice = product.discountedPrice,
            totalPrice = product.discountedPrice.multiply(BigDecimal.valueOf(item.quantity)),
        )
    }
}

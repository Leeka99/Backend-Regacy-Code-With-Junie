package io.dodn.commerce.core.domain

import io.dodn.commerce.core.enums.OrderState
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

@Service
class OrderService(
    private val orderFinder: OrderFinder,
    private val orderManager: OrderManager,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    fun create(user: User, newOrder: NewOrder): String {
        log.info("주문 생성 시작: userId={}, itemCount={}", user.id, newOrder.items.size)
        val orderKey = orderManager.create(user, newOrder)
        log.info("주문 생성 완료: userId={}, orderKey={}", user.id, orderKey)
        return orderKey
    }

    fun getOrders(user: User): List<OrderSummary> {
        log.debug("사용자 주문 목록 조회: userId={}", user.id)
        return orderFinder.findOrdersByUser(user)
    }

    fun getOrder(user: User, orderKey: String, state: OrderState): Order {
        log.debug("주문 상세 조회: userId={}, orderKey={}, state={}", user.id, orderKey, state)
        return orderFinder.findOrder(user, orderKey, state)
    }
}

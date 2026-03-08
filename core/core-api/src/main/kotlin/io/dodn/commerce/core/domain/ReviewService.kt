package io.dodn.commerce.core.domain

import io.dodn.commerce.core.enums.PointType
import io.dodn.commerce.core.support.OffsetLimit
import io.dodn.commerce.core.support.Page
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

@Service
class ReviewService(
    private val reviewFinder: ReviewFinder,
    private val reviewManager: ReviewManager,
    private val reviewPolicyValidator: ReviewPolicyValidator,
    private val pointHandler: PointHandler,
) {
    private val log = LoggerFactory.getLogger(javaClass)
    fun findRateSummary(target: ReviewTarget): RateSummary {
        log.debug("리뷰 평점 요약 조회: targetType={}, targetId={}", target.type, target.id)
        return reviewFinder.findRateSummary(target)
    }

    fun findReviews(target: ReviewTarget, offsetLimit: OffsetLimit): Page<Review> {
        log.debug("리뷰 목록 조회: targetType={}, targetId={}, offset={}, limit={}", 
            target.type, target.id, offsetLimit.offset, offsetLimit.limit)
        return reviewFinder.find(target, offsetLimit)
    }

    fun addReview(user: User, target: ReviewTarget, content: ReviewContent): Long {
        log.info("리뷰 등록 시작: userId={}, targetType={}, targetId={}", user.id, target.type, target.id)
        val reviewKey = reviewPolicyValidator.validateNew(user, target)
        val reviewId = reviewManager.add(reviewKey, target, content)
        pointHandler.earn(user, PointType.REVIEW, reviewId, PointAmount.REVIEW)
        log.info("리뷰 등록 완료: userId={}, reviewId={}", user.id, reviewId)
        return reviewId
    }

    fun updateReview(user: User, reviewId: Long, content: ReviewContent): Long {
        log.info("리뷰 수정 시작: userId={}, reviewId={}", user.id, reviewId)
        reviewPolicyValidator.validateUpdate(user, reviewId)
        val updatedReviewId = reviewManager.update(user, reviewId, content)
        log.info("리뷰 수정 완료: userId={}, reviewId={}", user.id, updatedReviewId)
        return updatedReviewId
    }

    fun removeReview(user: User, reviewId: Long): Long {
        log.info("리뷰 삭제 시작: userId={}, reviewId={}", user.id, reviewId)
        val deletedReviewId = reviewManager.delete(user, reviewId)
        pointHandler.deduct(user, PointType.REVIEW, deletedReviewId, PointAmount.REVIEW)
        log.info("리뷰 삭제 완료: userId={}, reviewId={}", user.id, deletedReviewId)
        return deletedReviewId
    }
}

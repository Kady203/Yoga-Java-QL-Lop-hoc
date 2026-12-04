package com.yoga.vita.repository;

import com.yoga.vita.entity.ClassReview;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

/**
 * Kho dữ liệu đánh giá lớp học (bảng {@code class_reviews}).
 * Phân hệ Quản lý lớp học dùng {@code findByClassId} (màn hình đánh giá của lớp) và
 * {@code deleteByClassId} (xóa đánh giá của lớp khi xóa lớp).
 */
public interface ClassReviewRepository extends JpaRepository<ClassReview, Long> {
    /** Lấy các đánh giá của một lớp. */
    List<ClassReview> findByClassId(Long classId);
    List<ClassReview> findByCustomerId(Long customerId);
    Optional<ClassReview> findByCustomerIdAndClassId(Long customerId, Long classId);
    boolean existsByCustomerIdAndClassId(Long customerId, Long classId);
    /** Xóa mọi đánh giá của một lớp. */
    void deleteByClassId(Long classId);
}

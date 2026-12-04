package com.yoga.vita.repository;

import com.yoga.vita.entity.Registration;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

/**
 * Kho dữ liệu đơn đăng ký (bảng {@code registrations}).
 * Phân hệ Quản lý lớp học chỉ dùng các phương thức theo mã lớp:
 * {@code findByClassId} (xem chi tiết lớp), {@code countByClassIdAndStatus} (đếm đơn theo trạng thái)
 * và {@code deleteByClassId} (xóa đơn đăng ký của lớp khi xóa lớp). Các phương thức còn lại
 * thuộc phân hệ đăng ký học viên.
 */
public interface RegistrationRepository extends JpaRepository<Registration, Long> {
    Optional<Registration> findByIdempotencyKey(String idempotencyKey);
    List<Registration> findByCustomerId(Long customerId);
    List<Registration> findByCustomerIdAndStatusIn(Long customerId, List<String> statuses);
    Optional<Registration> findByCustomerIdAndClassIdAndStatusIn(Long customerId, Long classId, List<String> statuses);
    List<Registration> findByClassIdAndStatus(Long classId, String status);
    /** Lấy các đơn đăng ký của một lớp: SELECT * FROM registrations WHERE class_id = ?. */
    List<Registration> findByClassId(Long classId);
    long countByStatus(String status);
    /** Đếm đơn của một lớp theo trạng thái (ví dụ CONFIRMED). */
    long countByClassIdAndStatus(Long classId, String status);
    /** Xóa mọi đơn đăng ký của một lớp (Spring Data nạp từng dòng rồi xóa từng dòng). */
    void deleteByClassId(Long classId);
    void deleteByCustomerId(Long customerId);
}

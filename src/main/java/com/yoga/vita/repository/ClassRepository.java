package com.yoga.vita.repository;

import com.yoga.vita.entity.YogaClass;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

/**
 * Kho dữ liệu của thực thể {@link YogaClass} (bảng {@code classes}).
 *
 * <p>Kế thừa {@link JpaRepository} nên có sẵn các thao tác {@code findAll}, {@code findById},
 * {@code save}, {@code deleteById}, {@code count}. Spring Data JPA tự sinh câu lệnh SQL
 * cho các phương thức khai báo thêm dựa trên tên phương thức.
 */
public interface ClassRepository extends JpaRepository<YogaClass, Long> {

    /**
     * Lấy các lớp do một giáo viên phụ trách.
     * Tương đương: {@code SELECT * FROM classes WHERE teacher_id = ?}.
     * Được dùng ở màn hình tổng quan của giáo viên.
     *
     * @param teacherId mã giáo viên
     * @return danh sách lớp của giáo viên (rỗng nếu chưa được phân công lớp nào)
     */
    List<YogaClass> findByTeacherId(Long teacherId);
}

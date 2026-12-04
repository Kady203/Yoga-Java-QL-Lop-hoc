package com.yoga.vita.controller;

import com.yoga.vita.repository.*;
import org.springframework.web.bind.annotation.*;

/**
 * API công khai, chỉ đọc, dành cho danh mục lớp học và giáo viên (tiền tố {@code /api/public}).
 *
 * <p>Đường dẫn {@code /api/public/**} được {@code SecurityConfig} cho phép truy cập không cần
 * đăng nhập, phục vụ khách xem thông tin lớp học. Với phân hệ Quản lý lớp học và lịch học,
 * lớp này chỉ <b>đọc</b> dữ liệu của bảng {@code classes}.
 */
@RestController
@RequestMapping("/api/public")
public class PublicCatalogController {

    private final ClassRepository classes;
    private final TeacherRepository teachers;

    /** Các kho dữ liệu được Spring tiêm vào qua hàm khởi tạo. */
    public PublicCatalogController(ClassRepository classes, TeacherRepository teachers) {
        this.classes = classes;
        this.teachers = teachers;
    }

    /** GET /api/public/classes – danh sách toàn bộ lớp học. */
    @GetMapping("/classes")
    public Object classes() {
        return classes.findAll();
    }

    /** GET /api/public/classes/{id} – một lớp theo mã; ném ngoại lệ nếu không tồn tại. */
    @GetMapping("/classes/{id}")
    public Object one(@PathVariable Long id) {
        return classes.findById(id).orElseThrow();
    }

    /** GET /api/public/teachers – danh sách giáo viên (thuộc phân hệ khác). */
    @GetMapping("/teachers")
    public Object teachers() {
        return teachers.findAll();
    }

    /** GET /api/public/teachers/{id} – một giáo viên theo mã (thuộc phân hệ khác). */
    @GetMapping("/teachers/{id}")
    public Object teacher(@PathVariable Long id) {
        return teachers.findById(id).orElseThrow();
    }
}

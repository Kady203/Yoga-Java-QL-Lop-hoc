package com.yoga.vita.controller;

import com.yoga.vita.entity.*;
import com.yoga.vita.repository.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.*;

/**
 * API REST (JSON) quản lý dữ liệu của hệ thống, ánh xạ tại tiền tố {@code /api}.
 *
 * <p><b>Phần thuộc phân hệ Quản lý lớp học và lịch học:</b> nhóm API {@code /api/classes}
 * (xem danh sách, xem một lớp, tạo, sửa, xóa lớp). Các nhóm API giáo viên, học viên và đơn
 * đăng ký bên dưới thuộc phân hệ khác, được giữ nguyên chỉ để lớp này hoạt động đầy đủ.
 *
 * <p><b>Lưu ý bảo mật:</b> do đường dẫn là {@code /api/...} chứ không phải
 * {@code /api/admin/...} nên {@code SecurityConfig} không yêu cầu quyền ADMIN
 * (cấu hình {@code anyRequest().permitAll()}). Vì vậy các API ghi dữ liệu dưới đây hiện
 * có thể được gọi mà không cần đăng nhập; cần bổ sung phân quyền trước khi triển khai thật.
 */
@RestController
@RequestMapping("/api")
public class AdminApiController {

    private final TeacherRepository teachers;
    private final ClassRepository classes;
    private final CustomerRepository customers;
    private final RegistrationRepository registrations;

    /** Các kho dữ liệu được Spring tiêm vào qua hàm khởi tạo (constructor injection). */
    public AdminApiController(TeacherRepository t, ClassRepository c, CustomerRepository cu, RegistrationRepository r) {
        teachers = t;
        classes = c;
        customers = cu;
        registrations = r;
    }

    // ==================================================================
    // NHÓM API LỚP HỌC  (/api/classes)  –  thuộc phân hệ của báo cáo
    // ==================================================================

    /** GET /api/classes – trả về toàn bộ danh sách lớp học dạng JSON. */
    @GetMapping("/classes")
    public List<YogaClass> getClasses() {
        return classes.findAll();
    }

    /**
     * POST /api/classes – tạo lớp mới từ nội dung JSON.
     * Không kiểm tra dữ liệu đầu vào. Trả về mã HTTP 201 kèm lớp vừa lưu.
     */
    @PostMapping("/classes")
    public ResponseEntity<YogaClass> addClass(@RequestBody YogaClass c) {
        return ResponseEntity.status(201).body(classes.save(c));
    }

    /**
     * GET /api/classes/{id} – trả về một lớp theo mã.
     * Ném {@code NoSuchElementException} nếu không tìm thấy ({@code orElseThrow}).
     */
    @GetMapping("/classes/{id}")
    public YogaClass clazz(@PathVariable Long id) {
        return classes.findById(id).orElseThrow();
    }

    /**
     * PUT /api/classes/{id} – cập nhật lớp.
     * Gán mã {@code id} từ đường dẫn rồi lưu toàn bộ đối tượng nhận được, vì vậy
     * trường nào không có trong JSON sẽ bị ghi thành rỗng (null).
     */
    @PutMapping("/classes/{id}")
    public YogaClass updateClass(@PathVariable Long id, @RequestBody YogaClass c) {
        c.setId(id);
        return classes.save(c);
    }

    /**
     * DELETE /api/classes/{id} – xóa lớp theo mã, trả về HTTP 204.
     * Khác với chức năng xóa trên giao diện web, API này không xóa trước các đơn đăng ký
     * và đánh giá của lớp nên có thể vi phạm khóa ngoại hoặc để lại dữ liệu mồ côi.
     */
    @DeleteMapping("/classes/{id}")
    public ResponseEntity<Void> deleteClass(@PathVariable Long id) {
        classes.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // ==================================================================
    // Các nhóm API dưới đây thuộc phân hệ khác (giữ nguyên, chỉ định dạng lại)
    // ==================================================================

    // ---- Giáo viên: /api/teachers ----

    @GetMapping("/teachers")
    public List<Teacher> getTeachers() {
        return teachers.findAll();
    }

    @PostMapping("/teachers")
    public ResponseEntity<Teacher> addTeacher(@RequestBody Teacher t) {
        return ResponseEntity.status(201).body(teachers.save(t));
    }

    @GetMapping("/teachers/{id}")
    public Teacher teacher(@PathVariable Long id) {
        return teachers.findById(id).orElseThrow();
    }

    @PutMapping("/teachers/{id}")
    public Teacher updateTeacher(@PathVariable Long id, @RequestBody Teacher t) {
        t.setId(id);
        return teachers.save(t);
    }

    @DeleteMapping("/teachers/{id}")
    public ResponseEntity<Void> deleteTeacher(@PathVariable Long id) {
        teachers.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // ---- Học viên: /api/customers ----

    @GetMapping("/customers")
    public List<Customer> getCustomers() {
        return customers.findAll();
    }

    @PostMapping("/customers")
    public ResponseEntity<Customer> addCustomer(@RequestBody Customer c) {
        return ResponseEntity.status(201).body(customers.save(c));
    }

    @GetMapping("/customers/{id}")
    public Customer customer(@PathVariable Long id) {
        return customers.findById(id).orElseThrow();
    }

    @PutMapping("/customers/{id}")
    public Customer updateCustomer(@PathVariable Long id, @RequestBody Customer c) {
        c.setId(id);
        return customers.save(c);
    }

    @DeleteMapping("/customers/{id}")
    public ResponseEntity<Void> deleteCustomer(@PathVariable Long id) {
        customers.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // ---- Đơn đăng ký: /api/registrations ----

    @GetMapping("/registrations")
    public List<Registration> getRegistrations() {
        return registrations.findAll();
    }

    /**
     * Tạo đơn đăng ký. Nếu có header {@code Idempotency-Key} và khóa đã tồn tại thì trả lại
     * đơn cũ (tránh tạo trùng khi gửi lặp), ngược lại gán khóa cho đơn mới.
     */
    @PostMapping("/registrations")
    public ResponseEntity<?> addRegistration(
            @RequestHeader(value = "Idempotency-Key", required = false) String key,
            @RequestBody Registration r) {
        if (key != null) {
            var old = registrations.findByIdempotencyKey(key);
            if (old.isPresent()) {
                return ResponseEntity.ok(old.get());
            }
            r.setIdempotencyKey(key);
        }
        return ResponseEntity.status(201).body(registrations.save(r));
    }

    @GetMapping("/registrations/{id}")
    public Registration registration(@PathVariable Long id) {
        return registrations.findById(id).orElseThrow();
    }

    @PutMapping("/registrations/{id}")
    public Registration updateRegistration(@PathVariable Long id, @RequestBody Registration r) {
        r.setId(id);
        return registrations.save(r);
    }

    @DeleteMapping("/registrations/{id}")
    public ResponseEntity<Void> deleteRegistration(@PathVariable Long id) {
        registrations.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    /** Chuyển đơn đăng ký sang trạng thái CONFIRMED. */
    @PostMapping("/registrations/{id}/confirm")
    public Registration confirm(@PathVariable Long id) {
        var r = registration(id);
        r.setStatus("CONFIRMED");
        return registrations.save(r);
    }

    /** Chuyển đơn đăng ký sang trạng thái CANCELLED. */
    @PostMapping("/registrations/{id}/cancel")
    public Registration cancel(@PathVariable Long id) {
        var r = registration(id);
        r.setStatus("CANCELLED");
        return registrations.save(r);
    }
}

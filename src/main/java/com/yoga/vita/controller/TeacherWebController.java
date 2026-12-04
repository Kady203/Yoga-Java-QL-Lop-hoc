package com.yoga.vita.controller;

import com.yoga.vita.entity.*;
import com.yoga.vita.repository.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.*;

/**
 * Bộ điều khiển giao diện web dành cho <b>giáo viên</b> (tiền tố {@code /teacher}).
 *
 * <p>Thuộc phân hệ Quản lý lớp học và lịch học ở phần: xem các lớp do giáo viên phụ trách
 * ({@link #dashboard}) và xem chi tiết một lớp ({@link #classDetail}). Các chức năng điểm danh
 * và xem đánh giá thuộc phân hệ khác, được giữ nguyên.
 *
 * <p>Quyền truy cập {@code /teacher/**} (TEACHER hoặc ADMIN) được khai báo ở
 * {@code SecurityConfig}; ngoài ra mỗi phương thức tự kiểm tra đã đăng nhập hay chưa
 * và chuyển về {@code /teacher/login} nếu chưa.
 */
@Controller
@RequestMapping("/teacher")
public class TeacherWebController {

    // Các kho dữ liệu được Spring tiêm vào qua hàm khởi tạo
    private final TeacherRepository teachers;
    private final ClassRepository classes;
    private final UserRepository users;
    private final RegistrationRepository registrations;
    private final AttendanceRepository attendances;
    private final ClassReviewRepository reviews;

    public TeacherWebController(TeacherRepository teachers,
                                ClassRepository classes,
                                UserRepository users,
                                RegistrationRepository registrations,
                                AttendanceRepository attendances,
                                ClassReviewRepository reviews) {
        this.teachers = teachers;
        this.classes = classes;
        this.users = users;
        this.registrations = registrations;
        this.attendances = attendances;
        this.reviews = reviews;
    }

    /**
     * Lấy tài khoản đang đăng nhập từ ngữ cảnh bảo mật của Spring Security.
     * Tên đăng nhập có thể là email hoặc tên đăng nhập (user_name).
     *
     * @return tài khoản đang đăng nhập; {@code null} nếu chưa đăng nhập hoặc không tìm thấy tài khoản
     */
    private User getAuthenticatedUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            return null;
        }
        String name = auth.getName();
        return users.findByEmail(name).or(() -> users.findByUserName(name)).orElse(null);
    }

    /**
     * Xác định hồ sơ giáo viên ứng với tài khoản đăng nhập.
     * <ol>
     *   <li>Nếu tài khoản có {@code teacherId}: lấy giáo viên theo mã đó.</li>
     *   <li>Nếu không có: dùng giáo viên <b>đầu tiên</b> trong bảng {@code teachers}
     *       (hành vi dự phòng hiện tại; có thể hiển thị lịch dạy của giáo viên khác).</li>
     * </ol>
     *
     * @param u tài khoản đang đăng nhập
     * @return giáo viên tương ứng; {@code null} nếu {@code u} rỗng hoặc chưa có giáo viên nào
     */
    private Teacher getCurrentTeacher(User u) {
        if (u == null) return null;
        if (u.getTeacherId() != null) {
            return teachers.findById(u.getTeacherId()).orElse(null);
        }
        List<Teacher> all = teachers.findAll();
        return all.isEmpty() ? null : all.get(0);
    }

    /**
     * Màn hình tổng quan của giáo viên: liệt kê các lớp được phân công.
     * GET {@code /teacher}, {@code /teacher/} hoặc {@code /teacher/dashboard}.
     * Dữ liệu đưa vào mô hình: {@code teacher}, {@code classes}, {@code currentUser}.
     *
     * @return tên mẫu {@code teacher/dashboard}; hoặc chuyển hướng về trang đăng nhập nếu chưa đăng nhập
     */
    @GetMapping({"", "/", "/dashboard"})
    public String dashboard(Model model) {
        User u = getAuthenticatedUser();
        if (u == null) return "redirect:/teacher/login";

        Teacher t = getCurrentTeacher(u);
        List<YogaClass> myClasses = t != null ? classes.findByTeacherId(t.getId()) : Collections.emptyList();

        model.addAttribute("teacher", t);
        model.addAttribute("classes", myClasses);
        model.addAttribute("currentUser", u);
        return "teacher/dashboard";
    }

    /**
     * Xem chi tiết một lớp (thông tin lớp và danh sách đơn đăng ký của lớp).
     * GET {@code /teacher/classes/{id}}. Dùng chung mẫu {@code admin/class_detail} với quản trị viên;
     * mẫu ẩn các liên kết chỉnh sửa khi vai trò là giáo viên.
     * Lưu ý: chưa kiểm tra lớp có thuộc giáo viên đang đăng nhập hay không.
     *
     * @param id mã lớp
     * @return mẫu chi tiết lớp; chuyển hướng về {@code /teacher/dashboard} nếu lớp không tồn tại
     */
    @GetMapping("/classes/{id}")
    public String classDetail(@PathVariable Long id, Model model) {
        User u = getAuthenticatedUser();
        if (u == null) return "redirect:/teacher/login";

        YogaClass c = classes.findById(id).orElse(null);
        if (c == null) return "redirect:/teacher/dashboard";

        List<Registration> regs = registrations.findByClassId(id);
        model.addAttribute("class", c);
        model.addAttribute("registrations", regs);
        model.addAttribute("currentUser", u);
        return "admin/class_detail";
    }

    /** Màn hình điểm danh của lớp (thuộc phân hệ điểm danh): liệt kê học viên đã xác nhận. */
    @GetMapping("/classes/{id}/attendance")
    public String classAttendance(@PathVariable Long id, Model model) {
        User u = getAuthenticatedUser();
        if (u == null) return "redirect:/teacher/login";

        YogaClass c = classes.findById(id).orElse(null);
        if (c == null) return "redirect:/teacher/dashboard";

        List<Registration> confirmed = registrations.findByClassIdAndStatus(id, "CONFIRMED");
        model.addAttribute("class", c);
        model.addAttribute("registrations", confirmed);
        model.addAttribute("currentUser", u);
        return "admin/attendance";
    }

    /** Ghi nhận điểm danh một học viên trong ngày hiện tại (thuộc phân hệ điểm danh). */
    @PostMapping("/classes/{id}/attendance")
    public String saveAttendance(@PathVariable Long id,
                                 @RequestParam("registration_id") Long regId,
                                 @RequestParam("status") String status,
                                 @RequestParam(value = "note", required = false) String note,
                                 RedirectAttributes flash) {
        User u = getAuthenticatedUser();
        if (u == null) return "redirect:/teacher/login";

        Attendance a = new Attendance();
        a.setRegistrationId(regId);
        a.setDate(LocalDate.now());
        a.setStatus(status);
        a.setNote(note);
        attendances.save(a);

        flash.addFlashAttribute("success", "Điểm danh học viên thành công!");
        return "redirect:/teacher/classes/" + id + "/attendance";
    }

    /** Xem các đánh giá của lớp (thuộc phân hệ đánh giá). */
    @GetMapping("/classes/{id}/reviews")
    public String classReviews(@PathVariable Long id, Model model) {
        User u = getAuthenticatedUser();
        if (u == null) return "redirect:/teacher/login";

        YogaClass c = classes.findById(id).orElse(null);
        if (c == null) return "redirect:/teacher/dashboard";

        model.addAttribute("class", c);
        model.addAttribute("reviews", reviews.findByClassId(id));
        model.addAttribute("currentUser", u);
        return "admin/class_reviews";
    }
}

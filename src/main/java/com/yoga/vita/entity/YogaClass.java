package com.yoga.vita.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Thực thể "Lớp Yoga" – ánh xạ với bảng {@code classes} trong cơ sở dữ liệu.
 *
 * <p>Thuộc phân hệ <b>Quản lý lớp học và lịch học</b>. Một bản ghi mô tả một lớp:
 * tên lớp, giáo viên phụ trách, lịch học trong tuần, khung giờ, thời hạn khóa học,
 * sĩ số tối đa, học phí, địa điểm và mô tả.
 *
 * <p>Quan hệ với các bảng khác:
 * <ul>
 *   <li>{@code teachers}: nhiều lớp - một giáo viên (khóa ngoại {@code teacher_id});</li>
 *   <li>{@code registrations}: một lớp - nhiều đơn đăng ký (khóa ngoại nằm ở bảng đăng ký).</li>
 * </ul>
 *
 * <p>Các phương thức {@link #getConfirmedCount()}, {@link #getAvailableSlots()} và
 * {@link #isFull()} là thuộc tính tính toán, không lưu xuống cơ sở dữ liệu.
 */
@Entity
@Table(name = "classes")
public class YogaClass {

    /** Khóa chính, do cơ sở dữ liệu tự tăng. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Mã giáo viên phụ trách (khóa ngoại tới {@code teachers.id}).
     * Đây là thuộc tính dùng để ghi dữ liệu; thuộc tính {@link #teacher} chỉ dùng để đọc.
     */
    @Column(name = "teacher_id")
    private Long teacherId;

    /**
     * Giáo viên phụ trách, nạp ngay khi đọc lớp (EAGER) để hiển thị tên giáo viên.
     * Dùng chung cột {@code teacher_id} nhưng ở chế độ chỉ đọc
     * ({@code insertable = false, updatable = false}) để tránh ghi trùng cột với {@link #teacherId}.
     */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "teacher_id", insertable = false, updatable = false)
    private Teacher teacher;

    /** Tên lớp (bắt buộc, tối đa 100 ký tự; không có ràng buộc duy nhất). */
    @Column(nullable = false, length = 100)
    private String name;

    /** Lịch học trong tuần dưới dạng chuỗi, ví dụ "Thứ 2 - 4 - 6" (tối đa 50 ký tự). */
    @Column(name = "lich_hoc", length = 50)
    private String lichHoc;

    /** Giờ bắt đầu của mỗi buổi học. */
    @Column(name = "start_time")
    private LocalTime startTime;

    /** Giờ kết thúc của mỗi buổi học. */
    @Column(name = "end_time")
    private LocalTime endTime;

    /** Ngày khai giảng của khóa học. */
    @Column(name = "start_date")
    private LocalDate startDate;

    /** Ngày kết thúc của khóa học. */
    @Column(name = "end_date")
    private LocalDate endDate;

    /** Sĩ số tối đa của lớp (số học viên được nhận). */
    private Integer quantity;

    /** Học phí của lớp, tối đa 10 chữ số trong đó có 2 chữ số thập phân. */
    @Column(precision = 10, scale = 2)
    private BigDecimal price;

    /** Địa điểm học (tối đa 100 ký tự). */
    @Column(length = 100)
    private String location;

    /** Mô tả nội dung lớp (tối đa 255 ký tự). */
    @Column(length = 255)
    private String description;

    /**
     * Danh sách đơn đăng ký của lớp (nạp chậm - LAZY).
     * Bị bỏ qua khi chuyển sang JSON ({@link JsonIgnore}) để tránh vòng lặp dữ liệu
     * giữa lớp và đơn đăng ký.
     */
    @JsonIgnore
    @OneToMany(mappedBy = "yogaClass", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Registration> registrations;

    /** Thời điểm tạo bản ghi; được gán một lần khi thêm mới và không cập nhật lại. */
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    /** Thời điểm cập nhật gần nhất. */
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /** Thời điểm xóa mềm; hiện chưa được chức năng nào sử dụng. */
    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    /** Gọi tự động trước khi thêm mới bản ghi: gán thời điểm tạo và cập nhật. */
    @PrePersist
    void prePersist() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
    }

    /** Gọi tự động trước khi cập nhật bản ghi: làm mới thời điểm cập nhật. */
    @PreUpdate
    void preUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // ------------------------------------------------------------------
    // Getter / setter của các thuộc tính ánh xạ cột
    // ------------------------------------------------------------------

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getTeacherId() { return teacherId; }
    public void setTeacherId(Long teacherId) { this.teacherId = teacherId; }

    public Teacher getTeacher() { return teacher; }
    public void setTeacher(Teacher teacher) { this.teacher = teacher; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getLichHoc() { return lichHoc; }
    public void setLichHoc(String lichHoc) { this.lichHoc = lichHoc; }

    public LocalTime getStartTime() { return startTime; }
    public void setStartTime(LocalTime startTime) { this.startTime = startTime; }

    public LocalTime getEndTime() { return endTime; }
    public void setEndTime(LocalTime endTime) { this.endTime = endTime; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    /** @return sĩ số tối đa; trả về 0 khi chưa có giá trị để tránh lỗi null ở giao diện. */
    public Integer getQuantity() { return quantity != null ? quantity : 0; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    /** @return học phí; trả về 0 khi chưa có giá trị để tránh lỗi null ở giao diện. */
    public BigDecimal getPrice() { return price != null ? price : BigDecimal.ZERO; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    @JsonIgnore
    public List<Registration> getRegistrations() { return registrations; }
    public void setRegistrations(List<Registration> registrations) { this.registrations = registrations; }

    // ------------------------------------------------------------------
    // Thuộc tính tính toán (không lưu xuống cơ sở dữ liệu)
    // ------------------------------------------------------------------

    /**
     * Đếm số học viên đã được xác nhận vào lớp, tức số đơn đăng ký có trạng thái
     * {@code CONFIRMED} (không phân biệt hoa thường).
     *
     * @return số đơn đã xác nhận; 0 nếu chưa nạp được danh sách đơn đăng ký hoặc có lỗi
     */
    @JsonIgnore
    public int getConfirmedCount() {
        try {
            if (registrations == null) return 0;
            return (int) registrations.stream()
                    .filter(r -> "CONFIRMED".equalsIgnoreCase(r.getStatus()))
                    .count();
        } catch (Exception e) {
            // Danh sách LAZY có thể chưa nạp được (phiên Hibernate đã đóng): coi như chưa có ai.
            return 0;
        }
    }

    /**
     * Tính số chỗ còn trống = sĩ số tối đa - số học viên đã xác nhận.
     *
     * @return số chỗ trống, không bao giờ âm (tối thiểu là 0)
     */
    @JsonIgnore
    public int getAvailableSlots() {
        return Math.max(0, getQuantity() - getConfirmedCount());
    }

    /** @return {@code true} nếu lớp đã hết chỗ (số chỗ trống không lớn hơn 0). */
    @JsonIgnore
    public boolean isFull() {
        return getAvailableSlots() <= 0;
    }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public LocalDateTime getDeletedAt() { return deletedAt; }
    public void setDeletedAt(LocalDateTime deletedAt) { this.deletedAt = deletedAt; }
}

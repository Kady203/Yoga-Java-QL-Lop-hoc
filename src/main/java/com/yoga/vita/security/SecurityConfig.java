package com.yoga.vita.security;

import com.yoga.vita.entity.User;
import com.yoga.vita.repository.UserRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Cấu hình bảo mật của ứng dụng (Spring Security 6): mã hóa mật khẩu, nạp tài khoản,
 * và quy tắc phân quyền theo đường dẫn.
 *
 * <p>Liên quan đến phân hệ Quản lý lớp học và lịch học:
 * <ul>
 *   <li>{@code /admin/**}: chỉ vai trò ADMIN (toàn bộ chức năng quản lý lớp học);</li>
 *   <li>{@code /teacher/**}: vai trò TEACHER hoặc ADMIN (giáo viên xem lớp phụ trách);</li>
 *   <li>{@code /classes/**}, {@code /api/public/**}: công khai, không cần đăng nhập.</li>
 * </ul>
 */
@Configuration
public class SecurityConfig {

    /** Bộ mã hóa mật khẩu BCrypt với độ mạnh 12; mật khẩu không lưu dạng rõ trong cơ sở dữ liệu. */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    /**
     * Nạp tài khoản khi đăng nhập: tìm theo email, nếu không có thì tìm theo tên đăng nhập.
     * Vai trò lấy từ cột {@code role}, chuẩn hóa về chữ hoa (mặc định CUSTOMER khi rỗng).
     *
     * @throws UsernameNotFoundException nếu không có tài khoản tương ứng
     */
    @Bean
    public UserDetailsService users(UserRepository repository) {
        return username -> {
            User u = repository.findByEmail(username)
                    .or(() -> repository.findByUserName(username))
                    .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

            String roleName = u.getRole() == null ? "CUSTOMER" : u.getRole().trim().toUpperCase();
            String loginName = u.getEmail() != null && !u.getEmail().isBlank() ? u.getEmail() : u.getUserName();

            return org.springframework.security.core.userdetails.User.withUsername(loginName)
                    .password(u.getPassword())
                    .roles(roleName)
                    .build();
        };
    }

    /** Bộ quản lý xác thực, được {@code AdminWebController} dùng để xử lý đăng nhập quản trị. */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration c) throws Exception {
        return c.getAuthenticationManager();
    }

    /**
     * Chuỗi bộ lọc bảo mật: khai báo đường dẫn công khai, đường dẫn theo vai trò và cấu hình đăng xuất.
     *
     * <p>Lưu ý: {@code anyRequest().permitAll()} cho phép mọi đường dẫn không được liệt kê,
     * trong đó có {@code /api/classes} của {@code AdminApiController}; bảo vệ CSRF đang bị tắt.
     */
    @Bean
    public SecurityFilterChain filter(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable()) // Keep disabled for easy API & form testing
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                    "/css/**", "/js/**", "/img/**", "/build/**", "/storage/**", "/favicon.ico",
                    "/", "/classes/**", "/teachers/**", "/authors", "/team", "/members", "/contact",
                    "/account/login", "/account/register", "/teacher/login", "/admin/login",
                    "/api/ping", "/api/public/**", "/api/login"
                ).permitAll()
                .requestMatchers(HttpMethod.POST, "/register", "/api/registrations").permitAll()
                .requestMatchers("/admin/**", "/api/admin/**").hasRole("ADMIN")
                .requestMatchers("/teacher/**").hasAnyRole("TEACHER", "ADMIN")
                .requestMatchers("/account/**", "/registered-classes/**").hasAnyRole("CUSTOMER", "ADMIN", "TEACHER")
                // Mọi đường dẫn còn lại (kể cả /api/classes) đều không yêu cầu đăng nhập
                .anyRequest().permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/account/logout")
                .logoutSuccessUrl("/?logout")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            );

        return http.build();
    }
}

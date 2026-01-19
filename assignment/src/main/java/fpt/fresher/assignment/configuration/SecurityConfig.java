package fpt.fresher.assignment.configuration;

import fpt.fresher.assignment.configuration.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter() {
        return new JwtAuthenticationFilter();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        // 1. Cho phép Đăng ký/Đăng nhập
                        .requestMatchers("/api/v1/auth/**").permitAll()

                        // 2. CẬP NHẬT: Cho phép khách xem danh sách sản phẩm (Public API)
                        // Tất cả các API bắt đầu bằng /api/v1/public/ đều không cần Token
                        .requestMatchers("/api/v1/public/**").permitAll()

                        // Cả Admin và Staff đều có quyền vào quản lý đơn hàng
                        .requestMatchers("/api/v1/admin/**").hasAnyRole("ADMIN", "STAFF")

                        // 3. Các API khác (như Quản lý kho, Admin) bắt buộc phải có Token
                        .anyRequest().authenticated()
                )
                // Chèn Filter kiểm tra JWT trước filter xác thực mặc định
                .addFilterBefore(jwtAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
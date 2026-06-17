package com.quickpay.controller;

import com.quickpay.dto.AuthRequest;
import com.quickpay.dto.AuthResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final PasswordEncoder passwordEncoder;

    // Giả lập Database lưu trữ người dùng (username -> encodedPassword)
    private final Map<String, String> userRepository = new ConcurrentHashMap<>();

    // Inject PasswordEncoder (BCrypt) thông qua Constructor
    public AuthController(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    // ==========================================
    // ENDPOINT ĐĂNG KÝ TÀI KHOẢN
    // ==========================================
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody AuthRequest request) {

        // 1. Kiểm tra username đã tồn tại chưa
        if (userRepository.containsKey(request.getUsername())) {
            // Trả về 409 Conflict nếu trùng lặp
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(new AuthResponse("Lỗi: Tên đăng nhập đã tồn tại trong hệ thống."));
        }

        // 2. Mã hóa mật khẩu an toàn bằng BCrypt
        String encodedPassword = passwordEncoder.encode(request.getPassword());

        // 3. Lưu vào hệ thống
        userRepository.put(request.getUsername(), encodedPassword);

        // 4. Trả về 201 Created khi tạo thành công
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new AuthResponse("Đăng ký tài khoản thành công!"));
    }

    // ==========================================
    // ENDPOINT ĐĂNG NHẬP
    // ==========================================
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest request) {

        // 1. Lấy mật khẩu đã mã hóa từ DB dựa trên username
        String storedEncodedPassword = userRepository.get(request.getUsername());

        // 2. Kiểm tra tài khoản có tồn tại không và so sánh mật khẩu
        // Sử dụng hàm matches() của PasswordEncoder để so khớp mật khẩu thô và mật khẩu băm
        if (storedEncodedPassword == null || !passwordEncoder.matches(request.getPassword(), storedEncodedPassword)) {
            // Trả về 401 Unauthorized nếu sai thông tin
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new AuthResponse("Lỗi: Sai tên đăng nhập hoặc mật khẩu."));
        }

        // 3. Trả về 200 OK nếu đăng nhập hợp lệ
        return ResponseEntity.ok(new AuthResponse("Đăng nhập thành công!"));
    }
}
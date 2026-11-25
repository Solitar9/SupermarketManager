package com.src.Controller;

import com.src.Controller.Base.BaseController;
import com.src.Controller.Filter.AuthFilter;
import com.src.Dto.Request.Auth.ChangePasswordRequest;
import com.src.Dto.Request.Auth.LoginRequest;
import com.src.Dto.Request.Auth.UpdateProfileRequest;
import com.src.Service.Interface.AuthService;

// Các API đăng nhập và tài khoản cá nhân, đường dẫn gốc /api/auth.
// Tham số boolean khi khai báo route: true = cần gửi token, false = không cần
public class AuthController extends BaseController {

    public AuthController(AuthService authService, AuthFilter authFilter) {
        super("/auth", authFilter);

        // POST /api/auth/login: đăng nhập bằng username/password, trả về accessToken (JWT)
        post("/login", false, LoginRequest.class,
                exchange -> authService.login(readBody(exchange, LoginRequest.class)));

        // GET /api/auth/me: lấy thông tin user đang đăng nhập dựa vào token
        get("/me", true,
                exchange -> authService.getCurrentUser(currentUserId(exchange)));

        // PUT /api/auth/me: cập nhật tên đăng nhập và họ tên của user đang đăng nhập
        put("/me", true, UpdateProfileRequest.class,
                exchange -> authService.updateProfile(currentUserId(exchange),
                        readBody(exchange, UpdateProfileRequest.class)));

        // PUT /api/auth/me/password: đổi mật khẩu, không trả về dữ liệu (data = null)
        put("/me/password", true, ChangePasswordRequest.class, exchange -> {
            authService.changePassword(currentUserId(exchange), readBody(exchange, ChangePasswordRequest.class));
            return null;
        });
    }
}

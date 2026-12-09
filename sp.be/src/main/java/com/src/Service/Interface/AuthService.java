package com.src.Service.Interface;

import com.src.Dto.Request.Auth.ChangePasswordRequest;
import com.src.Dto.Request.Auth.LoginRequest;
import com.src.Dto.Request.Auth.UpdateProfileRequest;
import com.src.Dto.Response.Auth.LoginResponse;
import com.src.Dto.Response.Auth.UserResponse;

// Controller chỉ làm việc qua interface, không phụ thuộc trực tiếp vào lớp Impl
public interface AuthService {

    // Kiểm tra tài khoản/mật khẩu, đúng thì cấp JWT
    LoginResponse login(LoginRequest request);

    // Lấy thông tin user đang đăng nhập theo id lấy từ token
    UserResponse getCurrentUser(Long userId);

    // Cập nhật tên đăng nhập và họ tên của user đang đăng nhập
    UserResponse updateProfile(Long userId, UpdateProfileRequest request);

    // Đổi mật khẩu của user đang đăng nhập, phải nhập đúng mật khẩu hiện tại
    void changePassword(Long userId, ChangePasswordRequest request);
}

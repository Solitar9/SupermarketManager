package com.src.Service.Impl;

import com.src.DbContext.Persistence.Db.SpDbContext;
import com.src.DbContext.Repository.Impl.UserRepository;
import com.src.Dto.Request.Auth.ChangePasswordRequest;
import com.src.Dto.Request.Auth.LoginRequest;
import com.src.Dto.Request.Auth.UpdateProfileRequest;
import com.src.Dto.Response.LoginResponse;
import com.src.Dto.Response.UserResponse;
import com.src.Entity.User;
import com.src.Exception.UserFriendlyException;
import com.src.Service.Base.BaseService;
import com.src.Service.Interface.AuthService;
import com.src.Shared.HttpRequest.Error.ErrorCodes;
import com.src.Util.JwtProvider;
import com.src.Util.PasswordHasher;

// Log đầu mỗi hàm ghi tên hàm + dữ liệu đầu vào để dễ debug, tuyệt đối không ghi mật khẩu ra log
public class AuthServiceImpl extends BaseService implements AuthService {

    private static final String TOKEN_TYPE = "Bearer";
    private static final int MIN_PASSWORD_LENGTH = 6;
    private static final int MAX_USERNAME_LENGTH = 50;
    private static final int MAX_FULL_NAME_LENGTH = 100;

    private final UserRepository userRepository;
    private final JwtProvider jwtProvider;

    public AuthServiceImpl(SpDbContext db, UserRepository userRepository, JwtProvider jwtProvider) {
        super(db);
        this.userRepository = userRepository;
        this.jwtProvider = jwtProvider;
    }

    // Đăng nhập: kiểm tra dữ liệu nhập -> tìm user -> so mật khẩu -> kiểm tra bị khóa -> cấp token
    @Override
    public LoginResponse login(LoginRequest request) {
        logger.info("login, username=" + (request == null ? null : request.getUsername()));

        if (request == null || isBlank(request.getUsername()) || isBlank(request.getPassword())) {
            throw new UserFriendlyException(ErrorCodes.BAD_REQUEST, "Vui lòng nhập tên đăng nhập và mật khẩu");
        }
        User user = db.inTransaction(() -> userRepository.findByUsername(request.getUsername().trim()))
                .orElse(null);
        // Không báo riêng "sai tên" hay "sai mật khẩu" để tránh lộ tài khoản tồn tại
        if (user == null || !PasswordHasher.verify(request.getPassword(), user.getPasswordHash())) {
            throw new UserFriendlyException(ErrorCodes.UNAUTHORIZED, "Sai tên đăng nhập hoặc mật khẩu");
        }
        if (!user.isActive()) {
            throw new UserFriendlyException(ErrorCodes.UNAUTHORIZED, "Tài khoản đã bị khóa");
        }
        return new LoginResponse(jwtProvider.generateToken(user), TOKEN_TYPE, jwtProvider.getExpiresInSeconds());
    }

    // Lấy user theo id trong token; user không còn tồn tại hoặc đã bị khóa thì coi như chưa đăng nhập
    @Override
    public UserResponse getCurrentUser(Long userId) {
        logger.info("getCurrentUser, userId=" + userId);

        User user = db.inTransaction(() -> userRepository.findById(userId))
                .filter(User::isActive)
                .orElseThrow(() -> new UserFriendlyException(ErrorCodes.UNAUTHORIZED));
        return mapper.map(user, UserResponse.class);
    }

    // Cập nhật thông tin: kiểm tra dữ liệu nhập -> kiểm tra trùng tên đăng nhập -> lưu
    @Override
    public UserResponse updateProfile(Long userId, UpdateProfileRequest request) {
        logger.info("updateProfile, userId=" + userId
                + ", username=" + (request == null ? null : request.getUsername())
                + ", fullName=" + (request == null ? null : request.getFullName()));

        if (request == null || isBlank(request.getUsername()) || isBlank(request.getFullName())) {
            throw new UserFriendlyException(ErrorCodes.BAD_REQUEST, "Vui lòng nhập tên đăng nhập và họ tên");
        }
        String username = request.getUsername().trim();
        String fullName = request.getFullName().trim();
        if (username.length() > MAX_USERNAME_LENGTH || fullName.length() > MAX_FULL_NAME_LENGTH) {
            throw new UserFriendlyException(ErrorCodes.BAD_REQUEST,
                    "Tên đăng nhập tối đa " + MAX_USERNAME_LENGTH + " ký tự, họ tên tối đa " + MAX_FULL_NAME_LENGTH + " ký tự");
        }

        User user = db.inTransaction(() -> {
            User current = userRepository.findById(userId)
                    .filter(User::isActive)
                    .orElseThrow(() -> new UserFriendlyException(ErrorCodes.UNAUTHORIZED));
            // Tên đăng nhập mới không được trùng với user khác
            boolean usernameTaken = userRepository.findByUsername(username)
                    .filter(other -> !other.getId().equals(userId))
                    .isPresent();
            if (usernameTaken) {
                throw new UserFriendlyException(ErrorCodes.FOUND, "Tên đăng nhập đã tồn tại");
            }
            current.setUsername(username);
            current.setFullName(fullName);
            return userRepository.save(current);
        });
        return mapper.map(user, UserResponse.class);
    }

    // Đổi mật khẩu: kiểm tra dữ liệu nhập -> so mật khẩu hiện tại -> băm mật khẩu mới rồi lưu
    @Override
    public void changePassword(Long userId, ChangePasswordRequest request) {
        logger.info("changePassword, userId=" + userId);

        if (request == null || isBlank(request.getCurrentPassword()) || isBlank(request.getNewPassword())) {
            throw new UserFriendlyException(ErrorCodes.BAD_REQUEST, "Vui lòng nhập mật khẩu hiện tại và mật khẩu mới");
        }
        if (request.getNewPassword().length() < MIN_PASSWORD_LENGTH) {
            throw new UserFriendlyException(ErrorCodes.BAD_REQUEST,
                    "Mật khẩu mới phải có ít nhất " + MIN_PASSWORD_LENGTH + " ký tự");
        }

        db.runInTransaction(() -> {
            User user = userRepository.findById(userId)
                    .filter(User::isActive)
                    .orElseThrow(() -> new UserFriendlyException(ErrorCodes.UNAUTHORIZED));
            if (!PasswordHasher.verify(request.getCurrentPassword(), user.getPasswordHash())) {
                throw new UserFriendlyException(ErrorCodes.BAD_REQUEST, "Mật khẩu hiện tại không đúng");
            }
            user.setPasswordHash(PasswordHasher.hash(request.getNewPassword()));
            userRepository.save(user);
        });
    }
}

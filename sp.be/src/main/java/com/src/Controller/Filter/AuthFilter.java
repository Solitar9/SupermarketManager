package com.src.Controller.Filter;

import com.src.Exception.UserFriendlyException;
import com.src.Shared.Constant.AppConstants;
import com.src.Shared.HttpRequest.Error.ErrorCodes;
import com.src.Util.JwtProvider;
import com.sun.net.httpserver.HttpExchange;

// Đọc header "Authorization: Bearer <token>", hợp lệ thì lưu id người dùng vào request
public class AuthFilter {

    private final JwtProvider jwtProvider;

    public AuthFilter(JwtProvider jwtProvider) {
        this.jwtProvider = jwtProvider;
    }

    public void authenticate(HttpExchange exchange) {
        String header = exchange.getRequestHeaders().getFirst(AppConstants.AUTH_HEADER);
        if (header == null || !header.startsWith(AppConstants.BEARER_PREFIX)) {
            throw new UserFriendlyException(ErrorCodes.UNAUTHORIZED);
        }
        String token = header.substring(AppConstants.BEARER_PREFIX.length());
        exchange.setAttribute(AppConstants.ATTR_CURRENT_USER, jwtProvider.verify(token));
    }
}

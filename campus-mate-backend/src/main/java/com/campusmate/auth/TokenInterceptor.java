package com.campusmate.auth;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campusmate.common.Result;
import com.campusmate.entity.UserToken;
import com.campusmate.mapper.UserTokenMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.time.LocalDateTime;

@Component
public class TokenInterceptor implements HandlerInterceptor {

    private final UserTokenMapper userTokenMapper;
    private final ObjectMapper objectMapper;

    public TokenInterceptor(UserTokenMapper userTokenMapper, ObjectMapper objectMapper) {
        this.userTokenMapper = userTokenMapper;
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (isPublicRequest(request)) {
            return true;
        }
        String auth = request.getHeader("Authorization");
        if (auth == null || !auth.startsWith("Bearer ")) {
            writeUnauthorized(response, "请先登录");
            return false;
        }
        String token = auth.substring("Bearer ".length()).trim();
        UserToken userToken = userTokenMapper.selectOne(new LambdaQueryWrapper<UserToken>().eq(UserToken::getToken, token));
        if (userToken == null || userToken.getExpireTime() == null || !LocalDateTime.now().isBefore(userToken.getExpireTime())) {
            if (userToken != null) {
                userTokenMapper.deleteById(userToken.getId());
            }
            writeUnauthorized(response, "登录已过期，请重新登录");
            return false;
        }
        LoginUserHolder.set(new LoginUserContext(userToken.getUserId(), token));
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        LoginUserHolder.clear();
    }

    private boolean isPublicRequest(HttpServletRequest request) {
        String method = request.getMethod();
        String uri = request.getRequestURI();
        if ("OPTIONS".equalsIgnoreCase(method)) {
            return true;
        }
        if ("POST".equalsIgnoreCase(method) && "/api/auth/wx-login".equals(uri)) {
            return true;
        }
        if ("POST".equalsIgnoreCase(method) && "/api/users/mock-login".equals(uri)) {
            return true;
        }
        if ("GET".equalsIgnoreCase(method) && "/api/posts".equals(uri)) {
            return true;
        }
        return "GET".equalsIgnoreCase(method) && uri.matches("/api/posts/\\d+");
    }

    private void writeUnauthorized(HttpServletResponse response, String message) throws Exception {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(objectMapper.writeValueAsString(Result.error(401, message)));
    }
}

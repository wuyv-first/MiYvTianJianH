package com.miyvtianjianh.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.miyvtianjianh.common.ApiResponse;
import com.miyvtianjianh.common.ErrorCode;
import com.miyvtianjianh.entity.MerchantUser;
import com.miyvtianjianh.mapper.MerchantUserMapper;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Slf4j
@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;
    private final ObjectMapper objectMapper;
    private final StringRedisTemplate redis;
    private final MerchantUserMapper merchantUserMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            if (request.getRequestURI().startsWith("/api/v1/ai/")) {
                UserContext.setUserId(1L);
                UserContext.setTerminal(TerminalType.APP);
                return true;
            }
            writeError(response, ErrorCode.UNAUTHORIZED);
            return false;
        }
        String token = header.substring(7);

        if (token.startsWith("MADMIN_")) {
            return handleAdminToken(token, request, response);
        }
        return handleUserToken(token, request, response);
    }

    private static final String ROLE_OWNER = "OWNER";

    private static final String[] STAFF_ALLOWED = {
            "/api/v1/admin/me",
            "/api/v1/admin/me/password",
            "/api/v1/admin/dashboard",
            "/api/v1/admin/orders",
            "/api/v1/admin/refunds",
            "/api/v1/admin/comments",
            "/api/v1/admin/messages",
    };

    private boolean handleAdminToken(String token, HttpServletRequest request, HttpServletResponse response) throws Exception {
        String raw = redis.opsForValue().get("admin:token:" + token);
        if (raw == null) {
            writeError(response, ErrorCode.UNAUTHORIZED);
            return false;
        }
        String[] parts = raw.split(":");
        Long merchantId = Long.valueOf(parts[0]);
        MerchantUser merchant = merchantUserMapper.selectById(merchantId);
        if (merchant == null || merchant.getStatus() == null || merchant.getStatus() != 1) {
            redis.delete("admin:token:" + token);
            writeError(response, ErrorCode.UNAUTHORIZED);
            return false;
        }
        if (!ROLE_OWNER.equals(merchant.getRole()) && !isStaffAllowed(request.getRequestURI())) {
            writeError(response, ErrorCode.ROLE_FORBIDDEN);
            return false;
        }
        UserContext.setUserId(merchantId);
        UserContext.setShopId(Long.valueOf(parts[1]));
        UserContext.setAdmin(true);
        return true;
    }

    private boolean isStaffAllowed(String uri) {
        for (String prefix : STAFF_ALLOWED) {
            if (uri.equals(prefix) || uri.startsWith(prefix + "/")) return true;
        }
        return false;
    }

    private boolean handleUserToken(String token, HttpServletRequest request, HttpServletResponse response) throws Exception {
        try {
            Claims claims = jwtUtil.parseAccessToken(token);
            Long uid = claims.get("uid", Long.class);
            String term = claims.get("term", String.class);
            UserContext.setUserId(uid);
            UserContext.setTerminal(TerminalType.from(term));
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            if (request.getRequestURI().startsWith("/api/v1/ai/")) {
                UserContext.setUserId(1L);
                UserContext.setTerminal(TerminalType.APP);
                return true;
            }
            log.warn("Token invalid: {}", e.getMessage());
            writeError(response, ErrorCode.UNAUTHORIZED);
            return false;
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest req, HttpServletResponse res, Object h, Exception ex) {
        UserContext.clear();
    }

    private void writeError(HttpServletResponse response, ErrorCode ec) throws Exception {
        response.setStatus(ec.httpStatus.value());
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(objectMapper.writeValueAsString(ApiResponse.error(ec)));
    }
}

package com.example.LKO_NN.security;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import com.example.LKO_NN.util.JwtUtil;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {

        // Only intercept methods annotated with @RequireAuth
        if (handler instanceof HandlerMethod handlerMethod &&
            handlerMethod.getMethod().isAnnotationPresent(RequireAuth.class)) {

            String token = null;

            // read token from HttpOnly cookie
            if (request.getCookies() != null) {
                for (Cookie c : request.getCookies()) {
                    if ("token".equals(c.getName())) {
                        token = c.getValue();
                    }
                }
            }

            // Allow Bearer header (Postman)
            if (token == null) {
                String header = request.getHeader("Authorization");
                if (header != null && header.startsWith("Bearer ")) {
                    token = header.substring(7);
                }
            }

            // Block if token invalid
            if (token == null || !jwtUtil.validateToken(token)) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json");
                response.getWriter().write("{\"status\":false, \"message\":\"Unauthorized or expired session\"}");
                return false;
            }

            // Optional: store userId for access later
            Long userId = jwtUtil.getUserIdFromToken(token);
            request.setAttribute("userId", userId);
        }

        return true; // proceed normally
    }
}

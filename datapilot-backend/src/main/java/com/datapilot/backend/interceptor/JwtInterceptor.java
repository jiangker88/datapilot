package com.datapilot.backend.interceptor;

import com.datapilot.backend.common.context.UserContext;
import com.datapilot.backend.common.result.Result;
import com.datapilot.backend.common.utils.JwtUtils;
import com.datapilot.backend.service.SysUserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;

@Component
public class JwtInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private SysUserService sysUserService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String authorizationHeader = request.getHeader("Authorization");

        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            String token = authorizationHeader.substring(7);
            try {
                String username = jwtUtils.validateToken(token);
                // 根据用户名查询用户ID
                Long userId = sysUserService.lambdaQuery()
                        .eq(com.datapilot.backend.model.entity.SysUser::getUsername, username)
                        .one()
                        .getId();
                UserContext.setCurrentUser(userId);
                return true;
            } catch (RuntimeException e) {
                sendUnauthorizedResponse(response, e.getMessage());
                return false;
            }
        } else {
            sendUnauthorizedResponse(response, "请先登录");
            return false;
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        UserContext.remove();
    }

    private void sendUnauthorizedResponse(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        
        Result<String> result = new Result<>();
        result.setCode(401);
        result.setMessage(message);
        
        ObjectMapper objectMapper = new ObjectMapper();
        response.getWriter().write(objectMapper.writeValueAsString(result));
    }
}
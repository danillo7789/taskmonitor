package com.example.taskmonitor.errs;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;


import java.io.IOException;
import java.util.Map;

@Component
public class JwtAuthErrorMessage implements AuthenticationEntryPoint {
    @Override
    public void commence(
            HttpServletRequest req,
            HttpServletResponse res,
            AuthenticationException authException
    ) throws IOException {
        res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        res.setContentType("application/json");

        Map<String, Object> body = Map.of(
                "success", false,
                "message", "Unauthorized or forbidden access!"
        );

        new ObjectMapper().writeValue(res.getOutputStream(), body);
    }
}
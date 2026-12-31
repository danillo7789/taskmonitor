package com.example.taskmonitor.config;

import com.example.taskmonitor.service.JwtService;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseCookie;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

// for token to be passed into Authorization header as Bearer token
//@Component
//public class JwtAuthFilter extends OncePerRequestFilter {
//
//    @Autowired private JwtService jwtService;
//    @Autowired private UserRepository userRepository;
//
//    @Override
//    protected void doFilterInternal(HttpServletRequest request,
//                                    HttpServletResponse response,
//                                    FilterChain filterChain)
//            throws ServletException, IOException {
//
//        String authHeader = request.getHeader("Authorization");
//        String token = null;
//        if (authHeader != null && authHeader.startsWith("Bearer ")) {
//            token = authHeader.substring(7);
//        }
//
//        if (token != null && jwtService.isValidToken(token) && SecurityContextHolder.getContext().getAuthentication() == null) {
//            String email = jwtService.decodeToken(token);
//            userRepository.findByEmail(email).ifPresent(user -> {
//                // no roles used here; will extend to grant authorities later
//                UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
//                        user.getEmail(),
//                        null, Collections.emptyList()
//                );
//                SecurityContextHolder.getContext().setAuthentication(auth);
//            });
//        }
//
//        filterChain.doFilter(request, response);
//    }
//}


@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    public JwtAuthFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String accessToken = null;
        String refreshToken = null;
        String role = null;

        // Read from cookies
        if (request.getCookies() != null) {
            for (Cookie cookie : request.getCookies()) {
                if ("accessToken".equals(cookie.getName())) {
                    accessToken = cookie.getValue();
                } else if ("refreshToken".equals(cookie.getName())) {
                    refreshToken = cookie.getValue();
                }
            }
        }

//        //Read from Authorization header
//        if (accessToken == null) {
//            String authHeader = request.getHeader("Authorization");
//            if (authHeader != null && authHeader.startsWith("Bearer ")) {
//                accessToken = authHeader.substring(7);
//            }
//        }

        // If access token is valid → proceed
        if (accessToken != null && jwtService.isValidToken("accessToken", accessToken)) {
            String email = jwtService.decodeToken("accessToken", accessToken);
            Claims claims = jwtService.getClaims("accessToken", accessToken);
            role = claims.get("role", String.class);
            setAuthentication(email, request, role);
        }
        // If access token is invalid but refresh token exists
        else if (refreshToken != null && jwtService.isValidToken("refreshToken", refreshToken)) {
            String email = jwtService.decodeToken("refreshToken", refreshToken);
            Claims claims = jwtService.getClaims("refreshToken", refreshToken);
            role = claims.get("role", String.class);
            // Generate a new access token
            String newAccess = jwtService.generateToken("accessToken", email, role);

            // create new accessToken cookie
            ResponseCookie newAccessCookie = ResponseCookie.from("accessToken", newAccess)
                    .httpOnly(true)
                    .secure(true)
                    .path("/")
                    .maxAge(15 * 60) // 15 minutes
                    .sameSite("Strict")
                    .build();
            ResponseCookie newRefreshCookie = ResponseCookie.from("accessToken", newAccess)
                    .httpOnly(true)
                    .secure(true)
                    .path("/")
                    .maxAge(24 * 60 * 60) // 1 day
                    .sameSite("Strict")
                    .build();

            // Set the new accessToken and refreshToken in the cookies
            response.addHeader("Set-Cookie", newAccessCookie.toString());
            response.addHeader("Set-Cookie", newRefreshCookie.toString());

            setAuthentication(email, request, role);
        }

        filterChain.doFilter(request, response);
    }

    private void setAuthentication(String email, HttpServletRequest request, String role) {
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority("ROLE_" + role);
        UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken(email, null, List.of(authority));
        auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        SecurityContextHolder.getContext().setAuthentication(auth);
    }
}
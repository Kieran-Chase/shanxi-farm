package com.farm.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.farm.common.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private JwtAuthFilter jwtAuthFilter;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.cors().and().csrf().disable()
            .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            .and()
            // 统一 403 响应格式，返回 JSON 而非默认的 HTML 页面
            .exceptionHandling()
                .accessDeniedHandler((req, res, ex) -> {
                    res.setStatus(403);
                    res.setContentType(MediaType.APPLICATION_JSON_VALUE + ";charset=UTF-8");
                    res.getWriter().write(new ObjectMapper().writeValueAsString(
                        Result.fail(403, "权限不足，禁止访问")));
                })
                .authenticationEntryPoint((req, res, ex) -> {
                    res.setStatus(401);
                    res.setContentType(MediaType.APPLICATION_JSON_VALUE + ";charset=UTF-8");
                    res.getWriter().write(new ObjectMapper().writeValueAsString(
                        Result.fail(401, "未登录或 Token 已过期")));
                })
            .and()
            .authorizeRequests()
            // ===== 完全公开（无需登录）=====
            .antMatchers(
                "/api/auth/**",
                "/api/product/list",
                "/api/product/detail/**",
                "/api/category/list",
                "/api/notice/list",
                "/api/notice/detail/**",
                "/api/file/upload",
                "/uploads/**",
                "/doc.html", "/webjars/**", "/swagger-resources/**", "/v2/api-docs/**"
            ).permitAll()

            // ===== 仅管理员（ROLE_ADMIN）=====
            .antMatchers(
                "/api/user/list",
                "/api/user/audit/**",
                "/api/product/audit/**",
                "/api/notice/add",
                "/api/notice/update",
                "/api/notice/delete/**",
                "/api/system/log/**",
                "/api/hadoop/**",
                "/api/dashboard/stats",
                "/api/dashboard/monthly-sales",
                "/api/dashboard/sales-by-category",
                "/api/dashboard/word-cloud",
                "/api/dashboard/order-status",
                "/api/dashboard/top-products",
                "/api/dashboard/top-farmers"
            ).hasRole("ADMIN")

            // ===== 仅农户（ROLE_FARMER）=====
            .antMatchers(
                "/api/product/add",
                "/api/product/update",
                "/api/product/delete/**",
                "/api/product/farmer",
                "/api/order/ship/**",
                "/api/order/farmer",
                "/api/consultation/farmer/**",
                "/api/consultation/reply/**",
                "/api/dashboard/farmer",
                "/api/dashboard/farmer/**"
            ).hasRole("FARMER")

            // ===== 仅买家（ROLE_BUYER）=====
            .antMatchers(
                "/api/cart/**",
                "/api/address/**",
                "/api/order/create",
                "/api/order/pay/**",
                "/api/order/confirm/**",
                "/api/order/refund/**",
                "/api/order/cancel/**",
                "/api/consultation/add"
            ).hasAnyRole("BUYER", "ADMIN")

            // ===== 登录即可（买家+农户+管理员）=====
            .antMatchers(
                "/api/user/info",
                "/api/user/profile",
                "/api/order/list",
                "/api/order/detail/**",
                "/api/consultation/list",
                "/api/prediction/**",
                "/api/heatmap/**"
            ).authenticated()

            .anyRequest().authenticated()
            .and()
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration c = new CorsConfiguration();
        c.setAllowedOrigins(Arrays.asList(
            "http://localhost:5173",
            "http://localhost:5177",
            "http://localhost:5178",
            "http://localhost:3000"
        ));
        c.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        c.setAllowedHeaders(Arrays.asList("*"));
        c.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource s = new UrlBasedCorsConfigurationSource();
        s.registerCorsConfiguration("/**", c);
        return s;
    }
}

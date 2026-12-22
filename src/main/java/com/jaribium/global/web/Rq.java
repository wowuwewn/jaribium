package com.jaribium.global.web;

import com.jaribium.global.exception.GlobalException;
import com.jaribium.global.security.SecurityUser;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

// 현재 요청의 로그인 회원과 응답 상태를 다룬다.
@Component
@RequestScope
@RequiredArgsConstructor
public class Rq {
    private final HttpServletResponse response;

    public SecurityUser getUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof SecurityUser user) {
            return user;
        }
        throw new GlobalException("401-1", "로그인이 필요합니다.");
    }

    public long getMemberId() {
        return getUser().getId();
    }

    public void setStatusCode(int statusCode) {
        response.setStatus(statusCode);
    }
}

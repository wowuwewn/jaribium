package com.jaribium.global.web;

import lombok.RequiredArgsConstructor;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

// 컨트롤러가 반환한 RsData의 코드를 실제 HTTP 상태 코드에 반영한다.
@Aspect
@Component
@RequiredArgsConstructor
public class ResponseAspect {
    private final Rq rq;

    @AfterReturning(
            pointcut = "@within(org.springframework.web.bind.annotation.RestController)",
            returning = "rsData")
    public void applyStatusCode(RsData<?> rsData) {
        rq.setStatusCode(rsData.getStatusCode());
    }
}

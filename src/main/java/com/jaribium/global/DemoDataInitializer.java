package com.jaribium.global;

import com.jaribium.member.Member;
import com.jaribium.member.MemberService;
import com.jaribium.removal.Area;
import com.jaribium.removal.RemovalService;
import com.jaribium.removal.TimeSlot;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.UUID;

// 시연 시작 상태: 죽전 A구역 같은 일정에 신청 2건
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.demo-data", havingValue = "true")
public class DemoDataInitializer implements ApplicationRunner {
    private final MemberService memberService;
    private final RemovalService removalService;

    @Override
    public void run(ApplicationArguments args) {
        LocalDate date = LocalDate.now().plusDays(3);
        apply("neighbor1", "이웃1", date, "침대 프레임");
        apply("neighbor2", "이웃2", date, "책상");
    }

    private void apply(String username, String nickname, LocalDate date, String furniture) {
        // 로그인할 일이 없는 계정이라 비밀번호는 임의의 값으로 둔다.
        Member member = memberService.join(username, UUID.randomUUID().toString(), nickname);
        removalService.apply(member.getId(), Area.JUKJEON_A, date, TimeSlot.AFTERNOON, furniture);
    }
}

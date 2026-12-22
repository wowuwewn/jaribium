package com.jaribium.member;

import com.jaribium.global.security.SecurityUser;
import com.jaribium.global.web.Rq;
import com.jaribium.global.web.RsData;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/members")
@RequiredArgsConstructor
public class MemberController {
    private final MemberService memberService;
    private final Rq rq;

    public record JoinRequest(
            @NotNull(message = "아이디를 입력해주세요.")
            @Pattern(regexp = "[a-z0-9]{4,20}", message = "아이디는 영문 소문자와 숫자 4~20자입니다.")
            String username,

            @NotNull(message = "비밀번호를 입력해주세요.")
            @Pattern(regexp = "[!-~]{8,64}", message = "비밀번호는 공백 없는 영문·숫자·기호 8~64자입니다.")
            String password,

            @NotBlank(message = "닉네임을 입력해주세요.")
            @Size(max = 20, message = "닉네임은 20자까지 입력할 수 있습니다.")
            String nickname
    ) {}

    public record MemberResponse(long id, String username, String nickname) {}

    @PostMapping
    public RsData<MemberResponse> join(@RequestBody @Valid JoinRequest body) {
        Member member = memberService.join(body.username(), body.password(), body.nickname().strip());
        return RsData.of("201-1", "회원가입이 완료되었습니다.",
                new MemberResponse(member.getId(), member.getUsername(), member.getNickname()));
    }

    @GetMapping("/me")
    public RsData<MemberResponse> me() {
        SecurityUser user = rq.getUser();
        return RsData.ok(new MemberResponse(user.getId(), user.getUsername(), user.getNickname()));
    }
}

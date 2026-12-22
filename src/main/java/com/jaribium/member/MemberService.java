package com.jaribium.member;

import com.jaribium.global.exception.GlobalException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MemberService {
    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public Member join(String username, String password, String nickname) {
        if (memberRepository.existsByUsername(username)) {
            throw new GlobalException("409-1", "이미 사용 중인 아이디입니다.");
        }
        return memberRepository.save(new Member(username, passwordEncoder.encode(password), nickname));
    }
}

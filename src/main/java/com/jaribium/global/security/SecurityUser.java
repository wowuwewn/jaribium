package com.jaribium.global.security;

import com.jaribium.member.Member;
import lombok.Getter;
import org.springframework.security.core.userdetails.User;

import java.util.List;

// 세션에 엔티티를 넣지 않고 필요한 값만 보관한다.
@Getter
public class SecurityUser extends User {
    private final long id;
    private final String nickname;

    public SecurityUser(Member member) {
        super(member.getUsername(), member.getPassword(), List.of());
        this.id = member.getId();
        this.nickname = member.getNickname();
    }
}

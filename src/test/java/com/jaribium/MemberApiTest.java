package com.jaribium;

import com.jaribium.member.Member;
import com.jaribium.member.MemberRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class MemberApiTest extends ApiTestSupport {
    @Autowired
    MemberRepository memberRepository;

    @Test
    @DisplayName("가입하면 비밀번호를 암호화해 저장하고 응답에는 넣지 않는다")
    void join() throws Exception {
        join("member1")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.username").value("member1"))
                .andExpect(jsonPath("$.data.password").doesNotExist());

        Member member = memberRepository.findByUsername("member1").orElseThrow();
        assertThat(member.getPassword()).isNotEqualTo(PASSWORD).startsWith("$2");
    }

    @Test
    @DisplayName("이미 있는 아이디로는 가입할 수 없다")
    void joinDuplicated() throws Exception {
        join("member1").andExpect(status().isCreated());
        join("member1").andExpect(status().isConflict());
    }

    @Test
    @DisplayName("형식에 맞지 않는 아이디로는 가입할 수 없다")
    void joinInvalid() throws Exception {
        join("a!").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.msg").value("아이디는 영문 소문자와 숫자 4~20자입니다."));
    }

    @Test
    @DisplayName("로그인한 세션으로 내 정보를 조회하고, 로그아웃하면 조회할 수 없다")
    void loginAndLogout() throws Exception {
        MockHttpSession session = joinAndLogin("member1");
        mvc.perform(get("/api/v1/members/me").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.username").value("member1"));

        mvc.perform(post("/api/v1/auth/logout").session(session).with(csrf())).andExpect(status().isOk());
        assertThat(session.isInvalid()).isTrue();
        mvc.perform(get("/api/v1/members/me")).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("비밀번호가 틀리면 로그인할 수 없다")
    void loginWithWrongPassword() throws Exception {
        join("member1");
        login("member1", "wrong-password").andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("CSRF 토큰이 없는 변경 요청은 거절한다")
    void rejectWithoutCsrfToken() throws Exception {
        mvc.perform(post("/api/v1/members").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isForbidden());
    }
}

package com.jaribium;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {"app.demo-data=false", "spring.datasource.url=jdbc:h2:mem:test"})
@AutoConfigureMockMvc
@Transactional
abstract class ApiTestSupport {
    static final String PASSWORD = "password1234";

    @Autowired
    MockMvc mvc;

    @Autowired
    ObjectMapper objectMapper;

    ResultActions join(String username) throws Exception {
        return mvc.perform(post("/api/v1/members").with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(
                        Map.of("username", username, "password", PASSWORD, "nickname", "닉네임"))));
    }

    ResultActions login(String username, String password) throws Exception {
        return mvc.perform(post("/api/v1/auth/login").with(csrf())
                .param("username", username)
                .param("password", password));
    }

    MockHttpSession joinAndLogin(String username) throws Exception {
        join(username).andExpect(status().isCreated());
        return (MockHttpSession) login(username, PASSWORD)
                .andExpect(status().isOk())
                .andReturn().getRequest().getSession(false);
    }
}

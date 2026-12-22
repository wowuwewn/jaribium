package com.jaribium;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.ResultActions;

import java.time.LocalDate;
import java.util.Map;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class RemovalApiTest extends ApiTestSupport {
    private static final LocalDate DATE = LocalDate.now().plusDays(3);

    @Test
    @DisplayName("3건이 되면 공동 작업 후보가 되고, 취소해서 2건이 되면 대기로 돌아간다")
    void candidateScenario() throws Exception {
        apply(joinAndLogin("member1"), "JUKJEON_A", DATE).andExpect(status().isCreated());
        apply(joinAndLogin("member2"), "JUKJEON_A", DATE).andExpect(status().isCreated());
        expectSlot(2, false);

        MockHttpSession session = joinAndLogin("member3");
        long id = idOf(apply(session, "JUKJEON_A", DATE).andExpect(status().isCreated()));
        expectSlot(3, true);

        cancel(session, id).andExpect(status().isOk());
        expectSlot(2, false);
        mvc.perform(get("/api/v1/requests/me").session(session))
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].status").value("CANCELED"));
    }

    @Test
    @DisplayName("지역이 다르면 따로 집계한다")
    void countByArea() throws Exception {
        apply(joinAndLogin("member1"), "JUKJEON_A", DATE);
        apply(joinAndLogin("member2"), "JUKJEON_B", DATE);

        mvc.perform(get("/api/v1/slots"))
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].requestCount").value(1))
                .andExpect(jsonPath("$.data[1].requestCount").value(1));
    }

    @Test
    @DisplayName("로그인하지 않으면 현황만 볼 수 있고 신청할 수 없다")
    void requireLogin() throws Exception {
        mvc.perform(get("/api/v1/slots")).andExpect(status().isOk());
        apply(new MockHttpSession(), "JUKJEON_A", DATE).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/requests/me")).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("다른 회원의 신청은 취소할 수 없다")
    void cancelOthers() throws Exception {
        long id = idOf(apply(joinAndLogin("member1"), "JUKJEON_A", DATE));
        cancel(joinAndLogin("member2"), id).andExpect(status().isForbidden());
        expectSlot(1, false);
    }

    @Test
    @DisplayName("같은 일정에 중복 신청할 수 없지만, 취소한 뒤에는 다시 신청할 수 있다")
    void applyTwice() throws Exception {
        MockHttpSession session = joinAndLogin("member1");
        long id = idOf(apply(session, "JUKJEON_A", DATE));
        apply(session, "JUKJEON_A", DATE).andExpect(status().isConflict());

        cancel(session, id).andExpect(status().isOk());
        cancel(session, id).andExpect(status().isConflict());
        apply(session, "JUKJEON_A", DATE).andExpect(status().isCreated());
        expectSlot(1, false);
    }

    @Test
    @DisplayName("지난 날짜와 없는 지역은 신청할 수 없다")
    void applyInvalid() throws Exception {
        MockHttpSession session = joinAndLogin("member1");
        apply(session, "JUKJEON_A", LocalDate.now().minusDays(1)).andExpect(status().isBadRequest());
        apply(session, "UNKNOWN", DATE).andExpect(status().isBadRequest());
    }

    private ResultActions apply(MockHttpSession session, String area, LocalDate date) throws Exception {
        return mvc.perform(post("/api/v1/requests").session(session).with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                        "area", area, "removalDate", date.toString(),
                        "timeSlot", "AFTERNOON", "furniture", "침대 프레임"))));
    }

    private ResultActions cancel(MockHttpSession session, long id) throws Exception {
        return mvc.perform(delete("/api/v1/requests/{id}", id).session(session).with(csrf()));
    }

    private long idOf(ResultActions result) throws Exception {
        return objectMapper.readTree(result.andReturn().getResponse().getContentAsByteArray())
                .at("/data/id").asLong();
    }

    private void expectSlot(int count, boolean candidate) throws Exception {
        mvc.perform(get("/api/v1/slots"))
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].areaLabel").value("죽전 A구역"))
                .andExpect(jsonPath("$.data[0].requestCount").value(count))
                .andExpect(jsonPath("$.data[0].candidate").value(candidate));
    }
}

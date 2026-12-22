package com.jaribium;

import com.jaribium.removal.RemovalService;
import com.jaribium.removal.SlotResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {"app.demo-data=true", "spring.datasource.url=jdbc:h2:mem:demo"})
class DemoDataTest {
    @Autowired
    RemovalService removalService;

    @Test
    @DisplayName("시연 데이터는 죽전 A구역 신청 2건, 대기 상태로 시작한다")
    void demoData() {
        assertThat(removalService.findSlots()).singleElement()
                .extracting(SlotResponse::areaLabel, SlotResponse::requestCount, SlotResponse::candidate)
                .containsExactly("죽전 A구역", 2L, false);
    }
}

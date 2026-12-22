package com.jaribium.removal;

import com.jaribium.global.web.Rq;
import com.jaribium.global.web.RsData;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/requests")
@RequiredArgsConstructor
public class RemovalRequestController {
    private final RemovalService removalService;
    private final Rq rq;

    public record ApplyRequest(
            @NotNull(message = "지역을 선택해주세요.") Area area,
            @NotNull(message = "날짜를 선택해주세요.") LocalDate removalDate,
            @NotNull(message = "시간대를 선택해주세요.") TimeSlot timeSlot,
            @NotBlank(message = "반출할 가구를 입력해주세요.")
            @Size(max = 50, message = "가구는 50자까지 입력할 수 있습니다.") String furniture
    ) {}

    @PostMapping
    public RsData<RemovalRequestResponse> apply(@RequestBody @Valid ApplyRequest body) {
        return RsData.of("201-1", "신청했습니다.", removalService.apply(
                rq.getMemberId(), body.area(), body.removalDate(), body.timeSlot(), body.furniture().strip()));
    }

    @GetMapping("/me")
    public RsData<List<RemovalRequestResponse>> mine() {
        return RsData.ok(removalService.findMine(rq.getMemberId()));
    }

    // 기록을 지우지 않고 상태만 취소로 바꾼다.
    @DeleteMapping("/{id}")
    public RsData<Void> cancel(@PathVariable long id) {
        removalService.cancel(rq.getMemberId(), id);
        return RsData.of("200-1", "신청을 취소했습니다.");
    }
}

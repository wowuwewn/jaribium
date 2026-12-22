package com.jaribium.removal;

import com.jaribium.global.web.RsData;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/slots")
@RequiredArgsConstructor
public class SlotController {
    private final RemovalService removalService;

    @GetMapping
    public RsData<List<SlotResponse>> list() {
        return RsData.ok(removalService.findSlots());
    }
}

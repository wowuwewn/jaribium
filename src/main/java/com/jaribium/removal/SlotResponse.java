package com.jaribium.removal;

import java.time.LocalDate;

public record SlotResponse(
        Area area,
        String areaLabel,
        LocalDate removalDate,
        TimeSlot timeSlot,
        String timeSlotLabel,
        long requestCount,
        int requiredCount,
        boolean candidate
) {
    public static SlotResponse of(SlotCount slot, int requiredCount) {
        return new SlotResponse(
                slot.area(), slot.area().getLabel(),
                slot.removalDate(),
                slot.timeSlot(), slot.timeSlot().getLabel(),
                slot.requestCount(), requiredCount,
                slot.requestCount() >= requiredCount);
    }
}

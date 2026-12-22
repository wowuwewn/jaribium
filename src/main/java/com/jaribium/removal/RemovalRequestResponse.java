package com.jaribium.removal;

import java.time.LocalDate;

public record RemovalRequestResponse(
        long id,
        String furniture,
        String areaLabel,
        LocalDate removalDate,
        String timeSlotLabel,
        RequestStatus status
) {
    public static RemovalRequestResponse from(RemovalRequest request) {
        RemovalSlot slot = request.getSlot();
        return new RemovalRequestResponse(
                request.getId(), request.getFurniture(),
                slot.getArea().getLabel(), slot.getRemovalDate(), slot.getTimeSlot().getLabel(),
                request.getStatus());
    }
}

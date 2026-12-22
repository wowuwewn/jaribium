package com.jaribium.removal;

import java.time.LocalDate;

public record SlotCount(Area area, LocalDate removalDate, TimeSlot timeSlot, Long requestCount) {
}

package com.jaribium.removal;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum TimeSlot {
    MORNING("오전 9~12시"),
    AFTERNOON("오후 1~5시"),
    EVENING("저녁 6~9시");

    private final String label;
}

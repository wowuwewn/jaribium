package com.jaribium.removal;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Area {
    JUKJEON_A("죽전 A구역"),
    JUKJEON_B("죽전 B구역"),
    JUKJEON_C("죽전 C구역");

    private final String label;
}

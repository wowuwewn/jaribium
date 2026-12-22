package com.jaribium.global.exception;

import com.jaribium.global.web.RsData;
import lombok.Getter;

@Getter
public class GlobalException extends RuntimeException {
    private final RsData<Void> rsData;

    public GlobalException(String resultCode, String msg) {
        super(resultCode + " " + msg);
        this.rsData = RsData.of(resultCode, msg);
    }
}

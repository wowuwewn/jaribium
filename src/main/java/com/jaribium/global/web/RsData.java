package com.jaribium.global.web;

import com.fasterxml.jackson.annotation.JsonIgnore;

// 모든 API가 같은 형태로 응답한다. 상태 코드는 resultCode 앞자리에서 얻는다. (예: "409-1" → 409)
public record RsData<T>(String resultCode, String msg, T data) {

    public static <T> RsData<T> of(String resultCode, String msg, T data) {
        return new RsData<>(resultCode, msg, data);
    }

    public static RsData<Void> of(String resultCode, String msg) {
        return new RsData<>(resultCode, msg, null);
    }

    public static <T> RsData<T> ok(T data) {
        return new RsData<>("200-1", "성공", data);
    }

    @JsonIgnore
    public int getStatusCode() {
        return Integer.parseInt(resultCode.split("-", 2)[0]);
    }
}

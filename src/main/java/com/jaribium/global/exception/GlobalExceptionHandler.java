package com.jaribium.global.exception;

import com.jaribium.global.web.RsData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.Comparator;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(GlobalException.class)
    public ResponseEntity<RsData<Void>> handle(GlobalException ex) {
        return toResponse(ex.getRsData());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<RsData<Void>> handle(MethodArgumentNotValidException ex) {
        String msg = ex.getBindingResult().getFieldErrors().stream()
                .min(Comparator.comparing(FieldError::getField))
                .map(FieldError::getDefaultMessage)
                .orElse("입력값을 확인해주세요.");
        return toResponse(RsData.of("400-1", msg));
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<RsData<Void>> handleBadRequest(Exception ex) {
        return toResponse(RsData.of("400-2", "요청 형식을 확인해주세요."));
    }

    // 동시에 같은 아이디나 같은 일정이 저장되면 DB의 유니크 제약조건이 막는다.
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<RsData<Void>> handle(DataIntegrityViolationException ex) {
        return toResponse(RsData.of("409-0", "동시에 처리된 요청이 있습니다. 다시 시도해주세요."));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<RsData<Void>> handle(Exception ex) {
        // 404, 405, 415처럼 스프링이 정한 상태 코드는 그대로 둔다.
        if (ex instanceof ErrorResponse error) {
            return toResponse(RsData.of(error.getStatusCode().value() + "-0", "요청을 처리할 수 없습니다."));
        }
        log.error("처리하지 못한 예외", ex);
        return toResponse(RsData.of("500-0", "서버 오류가 발생했습니다."));
    }

    private ResponseEntity<RsData<Void>> toResponse(RsData<Void> rsData) {
        return ResponseEntity.status(rsData.getStatusCode()).body(rsData);
    }
}

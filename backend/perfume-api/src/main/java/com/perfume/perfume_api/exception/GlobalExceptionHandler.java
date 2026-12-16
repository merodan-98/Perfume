package com.perfume.perfume_api.exception;

import com.perfume.perfume_api.common.ApiResponse;

import jakarta.validation.ConstraintViolationException;

import lombok.extern.slf4j.Slf4j;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // 사용자 조회 실패
    @ExceptionHandler(UserNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiResponse<Void> handleUserNotFound(
            UserNotFoundException e
    ) {
        return ApiResponse.fail(e.getMessage());
    }

    // 리소스 조회 실패
    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiResponse<Void> handleResourceNotFound(
            ResourceNotFoundException e
    ) {
        return ApiResponse.fail(e.getMessage());
    }

    // 잘못된 JSON 형식
    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse<Void> handleHttpMessageNotReadable(
            HttpMessageNotReadableException e
    ) {
        return ApiResponse.fail(
                "요청 JSON 형식 또는 입력값이 올바르지 않습니다."
        );
    }

    // RequestBody 유효성 검사 실패
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse<Void> handleValidationException(
            MethodArgumentNotValidException e
    ) {

        FieldError fieldError = e.getBindingResult()
                .getFieldErrors()
                .stream()
                .findFirst()
                .orElse(null);

        String message = fieldError != null
                ? fieldError.getDefaultMessage()
                : "입력값을 확인해 주세요.";

        return ApiResponse.fail(message);
    }

    // 파라미터 제약조건 위반
    @ExceptionHandler(ConstraintViolationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse<Void> handleConstraintViolation(
            ConstraintViolationException e
    ) {

        String message = e.getConstraintViolations()
                .stream()
                .findFirst()
                .map(violation -> violation.getMessage())
                .orElse("입력값을 확인해 주세요.");

        return ApiResponse.fail(message);
    }

    // Controller 메서드 유효성 검사 실패
    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ApiResponse<Void>> handleMethodValidation(
            HandlerMethodValidationException e
    ) {

        String message = e.isForReturnValue()
                ? "서버 내부 오류가 발생했습니다."
                : "요청 파라미터의 입력값을 확인해 주세요.";

        if (e.isForReturnValue()) {
            log.error("응답값 유효성 검사 실패", e);
        }

        return ResponseEntity
                .status(e.getStatusCode())
                .body(ApiResponse.fail(message));
    }

    // 잘못된 파라미터 타입
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse<Void> handleTypeMismatch(
            MethodArgumentTypeMismatchException e
    ) {

        return ApiResponse.fail(
                e.getName() + "의 입력 형식이 올바르지 않습니다."
        );
    }

    // 필수 요청 파라미터 누락
    @ExceptionHandler(MissingServletRequestParameterException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse<Void> handleMissingParameter(
            MissingServletRequestParameterException e
    ) {

        return ApiResponse.fail(
                e.getParameterName() + " 파라미터는 필수입니다."
        );
    }

    // 파일 업로드 용량 초과
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ApiResponse<Void>> handleMaxUploadSizeExceeded(
            MaxUploadSizeExceededException e
    ) {

        return ResponseEntity
                .status(413)
                .body(ApiResponse.fail(
                        "파일 업로드 허용 용량을 초과했습니다."
                ));
    }

    // 필수 Multipart 요청 데이터 누락
    @ExceptionHandler(MissingServletRequestPartException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse<Void> handleMissingRequestPart(
            MissingServletRequestPartException e
    ) {

        return ApiResponse.fail(
                e.getRequestPartName() + " 파라미터는 필수입니다."
        );
    }

    // 존재하지 않는 요청 경로
    @ExceptionHandler(NoResourceFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiResponse<Void> handleNoResourceFound(
            NoResourceFoundException e
    ) {
        return ApiResponse.fail(
                "요청한 경로를 찾을 수 없습니다."
        );
    }

    // 지원하지 않는 HTTP Method
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiResponse<Void>> handleMethodNotSupported(
            HttpRequestMethodNotSupportedException e
    ) {

        return ResponseEntity
                .status(HttpStatus.METHOD_NOT_ALLOWED)
                .headers(e.getHeaders())
                .body(ApiResponse.fail(
                        "지원하지 않는 HTTP 요청 방식입니다."
                ));
    }

    // 지원하지 않는 Content-Type
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ApiResponse<Void>> handleMediaTypeNotSupported(
            HttpMediaTypeNotSupportedException e
    ) {

        return ResponseEntity
                .status(HttpStatus.UNSUPPORTED_MEDIA_TYPE)
                .headers(e.getHeaders())
                .body(ApiResponse.fail(
                        "지원하지 않는 Content-Type입니다."
                ));
    }

    // DB 무결성 제약조건 위반
    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ApiResponse<Void> handleDataIntegrityViolation(
            DataIntegrityViolationException e
    ) {

        log.warn("데이터 무결성 제약조건 위반", e);

        return ApiResponse.fail(
                "데이터 충돌 또는 제약조건 위반이 발생했습니다."
        );
    }

    // 서비스에서 지정한 HTTP 상태 코드 처리
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiResponse<Void>> handleResponseStatus(
            ResponseStatusException e
    ) {

        String message = e.getReason() != null
                ? e.getReason()
                : "요청 처리 중 오류가 발생했습니다.";

        if (e.getStatusCode().is5xxServerError()) {
            log.error("서비스 처리 중 서버 오류 발생", e);
            message = "서비스 처리 중 오류가 발생했습니다.";
        }

        return ResponseEntity
                .status(e.getStatusCode())
                .headers(e.getHeaders())
                .body(ApiResponse.fail(message));
    }

    // 처리되지 않은 서버 내부 오류
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ApiResponse<Void> handleException(
            Exception e
    ) {

        log.error("처리되지 않은 서버 내부 오류 발생", e);

        return ApiResponse.fail(
                "서버 내부 오류가 발생했습니다."
        );
    }
}
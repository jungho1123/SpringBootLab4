package com.inspirecamp7.myspringboot4lab.book.exception.handler;

import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import com.inspirecamp7.myspringboot4lab.book.exception.code.ErrorCode;
import com.inspirecamp7.myspringboot4lab.book.exception.custom.BusinessException;
import com.inspirecamp7.myspringboot4lab.book.exception.respense.FieldErrorResponse;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler
	extends ResponseEntityExceptionHandler {

	// 1. 업무상 예외 처리
	@ExceptionHandler(BusinessException.class)
	public ProblemDetail handleBusinessException(
		BusinessException e) {

		return createProblemDetail(e.getErrorCode());
	}

	// 2. @Valid 입력값 검증 실패 처리
	@Override
	protected ResponseEntity<Object> handleMethodArgumentNotValid(
		MethodArgumentNotValidException e,
		HttpHeaders headers,
		HttpStatusCode status,
		WebRequest request) {

		List<FieldErrorResponse> errors =
			e.getBindingResult()
				.getFieldErrors()
				.stream()
				.map(error -> new FieldErrorResponse(
					error.getField(),
					error.getDefaultMessage()
				))
				.toList();

		ProblemDetail problemDetail =
			createProblemDetail(ErrorCode.INVALID_INPUT);

		problemDetail.setProperty("errors", errors);

		return handleExceptionInternal(
			e,
			problemDetail,
			headers,
			status,
			request
		);
	}

	// 3. 예상하지 못한 예외 처리
	@ExceptionHandler(Exception.class)
	public ProblemDetail handleUnexpectedException(Exception e) {

		log.error("예상하지 못한 서버 오류 발생", e);

		return createProblemDetail(
			ErrorCode.INTERNAL_SERVER_ERROR
		);
	}

	// 4. 공통 오류 응답 객체 생성
	private ProblemDetail createProblemDetail(
		ErrorCode errorCode) {

		ProblemDetail problemDetail =
			ProblemDetail.forStatusAndDetail(
				errorCode.getStatus(),
				errorCode.getMessage()
			);

		problemDetail.setProperty(
			"code", errorCode.getCode()
		);

		return problemDetail;
	}
}
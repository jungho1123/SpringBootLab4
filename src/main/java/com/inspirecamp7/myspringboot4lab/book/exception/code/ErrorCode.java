package com.inspirecamp7.myspringboot4lab.book.exception.code;

import org.springframework.http.HttpStatus;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {

	// 공통 오류
	INVALID_INPUT(
		HttpStatus.BAD_REQUEST,
		"COMMON_001",
		"잘못된 입력값입니다."
	),

	INTERNAL_SERVER_ERROR(
		HttpStatus.INTERNAL_SERVER_ERROR,
		"COMMON_002",
		"서버 내부 오류가 발생했습니다."
	),

	// 회원 관련 오류
	MEMBER_NOT_FOUND(
		HttpStatus.NOT_FOUND,
		"MEMBER_001",
		"존재하지 않는 회원입니다."
	),

	DUPLICATE_EMAIL(
		HttpStatus.CONFLICT,
		"MEMBER_002",
		"이미 사용 중인 이메일입니다."
	),

	INVALID_PASSWORD(
		HttpStatus.BAD_REQUEST,
		"MEMBER_003",
		"비밀번호가 올바르지 않습니다."
	);

	private final HttpStatus status;
	private final String code;
	private final String message;
}
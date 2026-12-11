package com.inspirecamp7.myspringboot4lab.book.global.exception.code;

import org.springframework.http.HttpStatus;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

//POST /api/books : 새 도서 등록
// GET /api/books : 모든 도서 조회
// GET /api/books/{id} : ID로 특정 도서 조회
// GET /api/books/isbn/{isbn}/ : ISBN으로 도서 조회
// PUT /api/books/{id}: 도서 정보 수정
// DELETE /api/books/{id} : 도서 삭제
@Getter
@RequiredArgsConstructor
public enum ErrorCode {
	INVALID_INPUT(
		HttpStatus.BAD_REQUEST,
		"INVALID_INPUT",
		"잘못된 입력값입니다."
	),

	BOOK_NOT_FOUND_BY_ID(
		HttpStatus.NOT_FOUND,
		"BOOK_NOT_FOUND_BY_ID",
		"해당 ID에 맞는 도서를 찾지 못했습니다."
	),

	BOOK_NOT_FOUND_BY_ISBN(
		HttpStatus.NOT_FOUND,
		"BOOK_NOT_FOUND_BY_ISBN",
		"해당 ISBN에 맞는 도서를 찾지 못했습니다."
	),
	PUBLISHER_NOT_FOUND_BY_ID(
		HttpStatus.NOT_FOUND,
		"PUBLISHER_NOT_FOUND_BY_ID",
		"해당 ID에 맞는 출판사를 찾지 못했습니다."
	),
	ERROR_ALREADY_EXISTS_ISBN(
		HttpStatus.CONFLICT,
		"ERROR_ALREADY_EXISTS_ISBN",
		"이미 존재하는 ISBN 입니다."
	),
	INTERNAL_SERVER_ERROR(
		HttpStatus.INTERNAL_SERVER_ERROR,
		"INTERNAL_SERVER_ERROR",
		"알 수 없는 오류가 발생했습니다."
	),
	PUBLISHER_DUPLICATE_NAME(
		HttpStatus.CONFLICT,
		"PUBLISHER_DUPLICATE_NAME",
		"이미 존재 하는 출판사 이름입니다."
	),
	PUBLISHER_NOT_FOUND_BY_NAME(
		HttpStatus.NOT_FOUND,
		"PUBLISHER_NOT_FOUND_BY_NAME",
		"해당 이름에 맞는 출판사를 찾지 못했습니다."
	),
	PUBLISHER_NOT_MISS_MATCH(
		HttpStatus.BAD_REQUEST,
		"PUBLISHER_NOT_MISS_MATCH",
		"변경을 원하는 ID , NAME에 해당하는 퍼블러셔가 일치 하지 않는다. ."
	),

	PUBLISHER_CAN_NOT_DELETE(
		HttpStatus.CONFLICT,
		"PUBLISHER_CAN_NOT_DELETE",
		"해당 출판사로 등록된 책이 있습니다."
	), ERROR_ALREADY_EXISTS_NAME(HttpStatus.CONFLICT, " ERROR_ALREADY_EXISTS_NAME", "이미 존재하는 출판사 이름 입니다.");

	private final HttpStatus status;
	private final String code;
	private final String message;
}
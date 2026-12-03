package com.inspirecamp7.myspringboot4lab.book.global.response;

public record ApiResponse<T>(
	boolean success,
	String code,
	String message,
	T data
) {

	// 성공 응답 생성
	public static <T> ApiResponse<T> success(
		String message, T data) {

		return new ApiResponse<>(
			true,
			"SUCCESS",
			message,
			data
		);
	}

	// 실패 응답 생성
	public static ApiResponse<Void> error(
		String code, String message) {

		return new ApiResponse<>(
			false,
			code,
			message,
			null
		);
	}
}
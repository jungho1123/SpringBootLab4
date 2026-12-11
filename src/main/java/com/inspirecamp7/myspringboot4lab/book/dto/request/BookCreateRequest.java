package com.inspirecamp7.myspringboot4lab.book.dto.request;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonAlias;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record BookCreateRequest(

	@NotBlank(message = "제목을 입력해 주세요.")
	@Size(max = 100, message = "제목은 100자 이하여야 합니다.")
	String title,

	@NotBlank(message = "저자를 입력해 주세요.")
	@Size(max = 50, message = "저자는 50자 이하여야 합니다.")
	String author,

	@NotBlank(message = "ISBN is required")
	@Pattern(regexp = "^(?=(?:\\D*\\d){10}(?:(?:\\D*\\d){3})?$)[\\d-]+$",
		message = "ISBN must be valid (10 or 13 digits, with or without hyphens)")
	String isbn,

	@NotNull(message = "가격을 입력해 주세요.")
	@PositiveOrZero(message = "가격은 0 이상이어야 합니다.")
	Integer price,

	@NotNull(message = "발행일을 입력해 주세요.")
	@PastOrPresent(message = "발행일은 미래 날짜일 수 없습니다.")
	LocalDate publishDate,

	@NotNull(message = "출판사 id 필수 ")
	Long publisherId,

	@JsonAlias("bookDetail")
	BookDetailCreateRequest bookDetailCreateRequest

) {
}

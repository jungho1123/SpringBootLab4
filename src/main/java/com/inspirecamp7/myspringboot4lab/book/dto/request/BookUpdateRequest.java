package com.inspirecamp7.myspringboot4lab.book.dto.request;

import java.time.LocalDate;

import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record BookUpdateRequest(

	@Size(max = 100, message = "제목은 100자 이하여야 합니다.")
	@Pattern(
		regexp = "(?s).*\\P{javaWhitespace}.*",
		message = "제목은 공백으로만 구성할 수 없습니다."
	)
	String title,

	@Size(max = 50, message = "저자는 50자 이하여야 합니다.")
	@Pattern(
		regexp = "(?s).*\\P{javaWhitespace}.*",
		message = "저자는 공백으로만 구성할 수 없습니다."
	)
	String author,

	@Pattern(regexp = "^(?=(?:\\D*\\d){10}(?:(?:\\D*\\d){3})?$)[\\d-]+$",
		message = "ISBN must be valid (10 or 13 digits, with or without hyphens)")
	String isbn,

	@PositiveOrZero(message = "가격은 0 이상이어야 합니다.")
	Integer price,

	@PastOrPresent(message = "발행일은 미래 날짜일 수 없습니다.")
	LocalDate publishDate

) {
}

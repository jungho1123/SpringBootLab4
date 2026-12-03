package com.inspirecamp7.myspringboot4lab.book.dto.request;

import java.time.LocalDate;

import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record BookUpdateRequest(

	@Size(min = 1, max = 100)
	@Pattern(
		regexp = "(?s).*\\s.*",
		message = "제목은 공백으로만 구성 할 수 없습니다."
	)
	String title,
	@Size(min = 1, max = 50)
	@Pattern(
		regexp = "(?s).*\\s.*",
		message = "저자는 공백으로만 구성 할 수 없습니다."
	)
	String author,
	@PositiveOrZero(message = "가격은 0이거나 양수 여야합니다")
	Integer price,
	@PastOrPresent
	LocalDate publishDate

) {
}

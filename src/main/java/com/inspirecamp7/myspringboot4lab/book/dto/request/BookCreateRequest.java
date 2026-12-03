package com.inspirecamp7.myspringboot4lab.book.dto.request;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.PositiveOrZero;

public record BookCreateRequest(

	@NotBlank(message = "제목을 입력해 주세요")
	String title,
	@NotBlank(message = "저자를 입력해 주세요")
	String author,
	@NotBlank(message = "고유 번호를 입력해주세요")
	String isbn,
	@NotBlank @PositiveOrZero(message = "가격은 항상 양수 여야 합니다.")
	Integer price,
	@NotBlank(message = "발행일을 입력해 주세요") @PastOrPresent(message = "발행일은 미래 날짜일 수 없습니다.")
	LocalDate publishDate

) {
}

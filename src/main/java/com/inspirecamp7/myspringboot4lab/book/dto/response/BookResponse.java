package com.inspirecamp7.myspringboot4lab.book.dto.response;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonUnwrapped;
import com.inspirecamp7.myspringboot4lab.book.entity.Book;
import com.inspirecamp7.myspringboot4lab.book.entity.BookDetail;

public record BookResponse(
	// Long id,
	// String title,
	// String author,
	// String isbn,
	// Integer price,
	// LocalDate publishDate,
	@JsonUnwrapped BookSimpleResponse bookSimpleResponse,
	Integer price,
	LocalDate publishDate,
	BookDetailResponse bookDetail
) {
	public static BookResponse fromEntity(Book book) {
		BookDetail bookDetail = book.getBookDetail();
		BookDetailResponse detailResponse = bookDetail != null
			? BookDetailResponse.fromEntity(bookDetail)
			: null;

		return new BookResponse(
			BookSimpleResponse.fromEntity(book),
			book.getPrice(),
			book.getPublishDate(),
			detailResponse
		);
	}

}

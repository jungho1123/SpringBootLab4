package com.inspirecamp7.myspringboot4lab.book.dto.response;

import com.inspirecamp7.myspringboot4lab.book.entity.Book;

public record BookSimpleResponse(
	Long id,
	String title,
	String author,
	String isbn

) {
	public static BookSimpleResponse fromEntity(Book book) {
		return new BookSimpleResponse(
			book.getId(),
			book.getTitle(),
			book.getAuthor(),
			book.getIsbn()

		);

	}

}

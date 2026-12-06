package com.inspirecamp7.myspringboot4lab.book.dto.response.book;

import com.inspirecamp7.myspringboot4lab.book.entity.Book;

/**
 * 특정 출판사를 조회할 때 내부 books 리스트에 들어가는 DTO.
 */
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

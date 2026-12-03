package com.inspirecamp7.myspringboot4lab.book.dto.response;

import java.time.LocalDate;

import com.inspirecamp7.myspringboot4lab.book.entity.Book;

import lombok.Builder;

@Builder
public record BookResponse(
	Long id,
	String title,
	String author,
	String isbn,
	Integer price,
	LocalDate publishDate
) {
	public static BookResponse fromEntity(Book book) {
		return BookResponse.builder()
			.id(book.getId())
			.title(book.getTitle())
			.author(book.getAuthor())
			.isbn(book.getIsbn())
			.price(book.getPrice())
			.publishDate(book.getPublishDate())
			.build();
	}
}

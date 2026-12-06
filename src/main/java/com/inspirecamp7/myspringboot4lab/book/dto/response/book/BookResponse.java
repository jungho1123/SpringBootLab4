package com.inspirecamp7.myspringboot4lab.book.dto.response.book;

import java.time.LocalDate;

import com.inspirecamp7.myspringboot4lab.book.dto.response.publisher.PublisherSimpleResponse;
import com.inspirecamp7.myspringboot4lab.book.entity.Book;

public record BookResponse(
	Long id,
	String title,
	String author,
	String isbn,
	Integer price,
	LocalDate publishDate,
	PublisherSimpleResponse publisher,
	BookDetailResponse bookDetail

) {
	public static BookResponse fromEntity(Book book) {
		return new BookResponse(
			book.getId(),
			book.getTitle(),
			book.getAuthor(),
			book.getIsbn(),
			book.getPrice(),
			book.getPublishDate(),
			PublisherSimpleResponse.fromEntity(book.getPublisher()),
			BookDetailResponse.fromEntity(book.getBookDetail())
		);
	}

}

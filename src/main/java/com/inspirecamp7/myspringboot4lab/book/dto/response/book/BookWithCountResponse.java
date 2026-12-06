package com.inspirecamp7.myspringboot4lab.book.dto.response.book;

import java.time.LocalDate;

import com.inspirecamp7.myspringboot4lab.book.dto.response.publisher.PublisherSummaryResponse;
import com.inspirecamp7.myspringboot4lab.book.entity.Book;

/**
 * 모든 도서 조회 전용 DTO.
 */
public record BookWithCountResponse(
	Long id,
	String title,
	String author,
	String isbn,
	Integer price,
	LocalDate publishDate,
	PublisherSummaryResponse publisher,
	BookDetailResponse bookDetail
) {
	public static BookWithCountResponse fromEntity(
		Book book,
		long bookCount
	) {
		return new BookWithCountResponse(
			book.getId(),
			book.getTitle(),
			book.getAuthor(),
			book.getIsbn(),
			book.getPrice(),
			book.getPublishDate(),
			PublisherSummaryResponse.fromEntity(
				book.getPublisher(), bookCount
			),
			BookDetailResponse.fromEntity(book.getBookDetail())
		);
	}
}

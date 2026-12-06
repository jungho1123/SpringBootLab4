package com.inspirecamp7.myspringboot4lab.book.dto.response.publisher;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonUnwrapped;
import com.inspirecamp7.myspringboot4lab.book.dto.response.book.BookSimpleResponse;
import com.inspirecamp7.myspringboot4lab.book.entity.Publisher;

public record PublisherResponse(
	@JsonUnwrapped PublisherSimpleResponse simpleResponse,
	Long bookCount, List<BookSimpleResponse> books
) {
	public static PublisherResponse fromEntity(Publisher publisher, Long bookCount) {
		List<BookSimpleResponse> books = publisher.getBooks().stream()
			.map(BookSimpleResponse::fromEntity)
			.toList();

		return new PublisherResponse(
			PublisherSimpleResponse.fromEntity(publisher),
			bookCount,
			books
		);
	}
}

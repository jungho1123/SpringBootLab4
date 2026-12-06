package com.inspirecamp7.myspringboot4lab.book.dto.response.publisher;

import java.time.LocalDate;

import com.inspirecamp7.myspringboot4lab.book.entity.Publisher;

public record PublisherSummaryResponse(
	Long id,
	String name,
	LocalDate establishedDate,
	String address,
	long bookCount
) {
	public static PublisherSummaryResponse fromEntity(
		Publisher publisher,
		long bookCount
	) {

		return new PublisherSummaryResponse(
			publisher.getId(),
			publisher.getName(),
			publisher.getEstablishedDate(),
			publisher.getAddress(),
			bookCount
		);
	}
}
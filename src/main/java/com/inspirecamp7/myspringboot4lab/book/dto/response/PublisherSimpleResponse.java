package com.inspirecamp7.myspringboot4lab.book.dto.response;

import java.time.LocalDate;

import com.inspirecamp7.myspringboot4lab.book.entity.Publisher;

public record PublisherSimpleResponse(

	Long id,
	String name,
	LocalDate establishedDate,
	String address,
	Long bookCount

) {
	public static PublisherSimpleResponse fromEntity(Publisher publisher, Long bookCount) {
		return new PublisherSimpleResponse(
			publisher.getId(),
			publisher.getName(),
			publisher.getEstablishedDate(),
			publisher.getAddress(),
			bookCount
		);
	}
}

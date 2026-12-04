package com.inspirecamp7.myspringboot4lab.book.dto.response;

import com.inspirecamp7.myspringboot4lab.book.entity.BookDetail;

public record BookDetailResponse(
	Long id,
	String description,
	String language,
	Integer pageCount,
	String publisher,
	String coverImageUrl,
	String edition

) {
	public static BookDetailResponse fromEntity(BookDetail bookDetail) {
		return new BookDetailResponse(
			bookDetail.getId(),
			bookDetail.getDescription(),
			bookDetail.getLanguage(),
			bookDetail.getPageCount(),
			bookDetail.getPublisher(),
			bookDetail.getCoverImageUrl(),
			bookDetail.getEdition()
		);
	}
}

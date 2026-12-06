package com.inspirecamp7.myspringboot4lab.book.dto.response.book;

import com.inspirecamp7.myspringboot4lab.book.entity.BookDetail;

/**
 * 모든 도서 API에서 공통으로 사용하는 상세 정보 DTO.
 * @param id
 * @param description
 * @param language
 * @param pageCount
 * @param publisher
 * @param coverImageUrl
 * @param edition
 */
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
		if (bookDetail == null) {
			return null;
		}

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

package com.inspirecamp7.myspringboot4lab.book.dto.response.book;

/**
 * 특정 출판사를 조회할 때 내부 books 리스트에 들어가는 DTO.
 */
public record BookSimpleResponse(
	Long id,
	String title,
	String author,
	String isbn
) {
}

package com.inspirecamp7.myspringboot4lab.book.dto.request;

public record BookDetailCreateRequest(
	String description,
	String language,
	Integer pageCount,
	String publisher,
	String coverImageUrl,
	String edition

) {

}

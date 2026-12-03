package com.inspirecamp7.myspringboot4lab.book.exception.respense;

public record FieldErrorResponse(
	String field,
	String message
) {
}

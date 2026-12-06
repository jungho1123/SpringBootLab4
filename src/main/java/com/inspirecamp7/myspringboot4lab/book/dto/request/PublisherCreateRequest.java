package com.inspirecamp7.myspringboot4lab.book.dto.request;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

public record PublisherCreateRequest(
	@NotBlank(message = "Publisher name is required")
	@Size(max = 100, message = "Publisher name cannot exceed 100 characters")
	String name,

	@PastOrPresent(message = "Established date cannot be in the future")
	LocalDate establishedDate,

	@Size(max = 200, message = "Address cannot exceed 200 characters")
	String address
) {
}

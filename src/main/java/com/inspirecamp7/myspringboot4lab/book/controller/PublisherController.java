package com.inspirecamp7.myspringboot4lab.book.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.inspirecamp7.myspringboot4lab.book.dto.request.PublisherCreateRequest;
import com.inspirecamp7.myspringboot4lab.book.dto.request.PublisherUpdateRequest;
import com.inspirecamp7.myspringboot4lab.book.dto.response.book.BookResponse;
import com.inspirecamp7.myspringboot4lab.book.dto.response.publisher.PublisherResponse;
import com.inspirecamp7.myspringboot4lab.book.dto.response.publisher.PublisherSummaryResponse;
import com.inspirecamp7.myspringboot4lab.book.global.response.ApiResponse;
import com.inspirecamp7.myspringboot4lab.book.service.PublisherService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/publishers")
@RequiredArgsConstructor
public class PublisherController {
	private final PublisherService publisherService;

	@GetMapping
	public ResponseEntity<ApiResponse<List<PublisherSummaryResponse>>> getAllPublishers() {
		return ResponseEntity.ok(
			ApiResponse.success("모든 출판사 조회 성공", publisherService.findAllPublishers())
		);
	}

	@GetMapping("/{id}")
	public ResponseEntity<ApiResponse<PublisherResponse>> getPublisher(@PathVariable @Valid Long id) {
		return ResponseEntity.ok(
			ApiResponse.success("출판사 조회 성공", publisherService.getPublisherById(id))
		);
	}

	@GetMapping("/name/{name}")
	public ResponseEntity<ApiResponse<PublisherResponse>> getPublisherByName(@PathVariable @Valid String name) {
		return ResponseEntity.ok(
			ApiResponse.success("출판사 이름으로 조회 성공", publisherService.getPublisherByName(name))
		);
	}

	@GetMapping("/{id}/books")
	public ResponseEntity<ApiResponse<List<BookResponse>>> getBooksByPublisherId(@PathVariable @Valid Long id) {
		return ResponseEntity.ok(
			ApiResponse.success(
				"출판사별 도서 목록 조회",
				publisherService.findBooksByPublisherId(id)
			)
		);
	}

	@PostMapping
	public ResponseEntity<ApiResponse<PublisherResponse>> createPublisher(
		@RequestBody @Valid
		PublisherCreateRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED)
			.body(ApiResponse.success("새 출판사 생성 성공", publisherService.createPublisher(request))
			);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deletePublisher(
		@PathVariable @Valid Long id
	) {
		publisherService.deletePublisher(id);
		return ResponseEntity
			.status(HttpStatus.NO_CONTENT).build();
	}

	@PutMapping("/{id}")
	public ResponseEntity<ApiResponse<PublisherResponse>> updatePublisher(
		@PathVariable @Valid Long id,
		@RequestBody @Valid
		PublisherUpdateRequest request) {
		return ResponseEntity.ok(
			ApiResponse.success("출판사 수정 성공", publisherService.updatePublisher(id, request))
		);
	}

}

package com.inspirecamp7.myspringboot4lab.book.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.inspirecamp7.myspringboot4lab.book.dto.response.PublisherResponse;
import com.inspirecamp7.myspringboot4lab.book.dto.response.PublisherSimpleResponse;
import com.inspirecamp7.myspringboot4lab.book.global.response.ApiResponse;
import com.inspirecamp7.myspringboot4lab.book.service.PublisherService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/publishers")
@RequiredArgsConstructor
public class PublisherController {
	private final PublisherService publisherService;

	@GetMapping
	public ResponseEntity<ApiResponse<List<PublisherSimpleResponse>>> getAllPublishers() {
		return ResponseEntity.ok(
			ApiResponse.success("모든 출판사 조회 성공", publisherService.findAllPublishers())
		);
	}

	@GetMapping("/{id}")
	public ResponseEntity<ApiResponse<PublisherResponse>> getPublisher(@PathVariable Long id) {
		return ResponseEntity.ok(
			ApiResponse.success("출판사 조회 성공", publisherService.getPublisherById(id))
		);
	}
}

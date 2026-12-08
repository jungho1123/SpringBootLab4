package com.inspirecamp7.myspringboot4lab.book.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.inspirecamp7.myspringboot4lab.book.dto.request.BookCreateRequest;
import com.inspirecamp7.myspringboot4lab.book.dto.request.BookDetailPatchRequest;
import com.inspirecamp7.myspringboot4lab.book.dto.request.BookPutRequest;
import com.inspirecamp7.myspringboot4lab.book.dto.request.BookUpdateRequest;
import com.inspirecamp7.myspringboot4lab.book.dto.response.book.BookResponse;
import com.inspirecamp7.myspringboot4lab.book.dto.response.book.BookWithCountResponse;
import com.inspirecamp7.myspringboot4lab.book.global.response.ApiResponse;
import com.inspirecamp7.myspringboot4lab.book.service.BookService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

// DELETE /api/books/{id} : 도서 삭제
@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookController {
	private final BookService service;

	//POST /api/books : 새 도서 등록
	@PostMapping
	public ResponseEntity<ApiResponse<BookResponse>> createBook(
		@RequestBody @Valid BookCreateRequest bookCreateRequest) {
		BookResponse response = service.createBook(bookCreateRequest);
		return ResponseEntity
			.status(HttpStatus.CREATED)
			.body(ApiResponse.success("도서가 등록되었습니다.", response));
	}

	// GET /api/books/{id} : ID로 특정 도서 조회
	@GetMapping("/{id}")
	public ResponseEntity<ApiResponse<BookResponse>> getBook(
		@PathVariable Long id
	) {
		return ResponseEntity.ok(
			ApiResponse.success("도서 조회 성공", service.getBookById(id))
		);
	}

	// GET /api/books/isbn/{isbn}/ : ISBN으로 도서 조회
	@GetMapping("/isbn/{isbn}/")
	public ResponseEntity<ApiResponse<BookResponse>> getBookByIsbn(
		@PathVariable String isbn
	) {
		return ResponseEntity.ok(ApiResponse.success("도서 isbn 조회 성공", service.getBookByIsbn(isbn)));
	}

	// GET /api/books : 모든 도서 조회
	@GetMapping
	public ResponseEntity<ApiResponse<List<BookWithCountResponse>>> getAllBooks() {
		return ResponseEntity.ok(ApiResponse.success("모든 도서 조회 성공", service.findAllBooks()));
	}

	// 패치 /api/books/{id}: Book의 일부 필드만 수정
	@PatchMapping("/{id}")
	public ResponseEntity<ApiResponse<BookResponse>> updateBook(
		@PathVariable Long id,
		@RequestBody @Valid BookUpdateRequest request
	) {
		return ResponseEntity.ok(
			ApiResponse.success("도서 수정 성공", service.updateBook(id, request))
		);
	}

	@PatchMapping("/{id}/detail")
	public ResponseEntity<ApiResponse<BookResponse>> updateBookDetail(
		@PathVariable Long id,
		@RequestBody BookDetailPatchRequest request) {
		return ResponseEntity.ok(
			ApiResponse.success("도서 디테일 수정", service.updateBookDetail(id, request)));
	}

	// DELETE /api/books/{id} : 도서 삭제
	@DeleteMapping("/{id}")
	public ResponseEntity<ApiResponse<Void>> deleteBook(
		@PathVariable Long id
	) {
		service.deleteBook(id);
		return ResponseEntity.status(204).body(ApiResponse.success("도서 삭제 성공", null));
	}

	@GetMapping("/search/author/")
	public ResponseEntity<ApiResponse<List<BookResponse>>> searchAuthor(
		@RequestParam
		@Valid
		String author) {
		return ResponseEntity.ok(ApiResponse.success("저자 이름으로 책찾기",
			service.getBooksByAuthor(author)));

	}

	@GetMapping("/search/title/")
	public ResponseEntity<ApiResponse<List<BookResponse>>> searchTitle(
		@RequestParam
		@Valid
		String title) {
		return ResponseEntity.ok(ApiResponse.success("책 이름으로 책찾기",
			service.getBooksByTitle(title)));

	}

	@PutMapping("/{id}")
	public ResponseEntity<ApiResponse<BookResponse>> updateBook(
		@Valid
		@PathVariable Long id,
		@RequestBody
		BookPutRequest request) {
		return ResponseEntity.ok(ApiResponse.success("PUT 으로 업데이트 성공", service.updateBookPut(id, request)));
	}

}

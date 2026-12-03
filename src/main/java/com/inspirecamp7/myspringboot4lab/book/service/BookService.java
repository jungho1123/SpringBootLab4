package com.inspirecamp7.myspringboot4lab.book.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.inspirecamp7.myspringboot4lab.book.dto.request.BookCreateRequest;
import com.inspirecamp7.myspringboot4lab.book.dto.response.BookResponse;
import com.inspirecamp7.myspringboot4lab.book.entity.Book;
import com.inspirecamp7.myspringboot4lab.book.global.exception.code.ErrorCode;
import com.inspirecamp7.myspringboot4lab.book.global.exception.custom.BusinessException;
import com.inspirecamp7.myspringboot4lab.book.repository.BookRepository;

import lombok.RequiredArgsConstructor;

//POST /api/books : 새 도서 등록
// GET /api/books : 모든 도서 조회
// GET /api/books/{id} : ID로 특정 도서 조회
// GET /api/books/isbn/{isbn}/ : ISBN으로 도서 조회
// PUT /api/books/{id}: 도서 정보 수정
// DELETE /api/books/{id} : 도서 삭제
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class BookService {

	private final BookRepository bookRepository;

	public BookResponse createBook(BookCreateRequest bookCreateRequest) {
		if (bookRepository.existsByIsbn(bookCreateRequest.isbn())) {
			throw new BusinessException(ErrorCode.ERROR_ALREADY_EXISTS_ISBN);
		}
		Book book = Book.builder()
			.title(bookCreateRequest.title())
			.author(bookCreateRequest.author())
			.isbn(bookCreateRequest.isbn())
			.price(bookCreateRequest.price())
			.publishDate()
			.build();
	}

	public List<BookResponse> findAll() {
		return bookRepository.findAll()
			.stream()
			.map(BookResponse::fromEntity)
			.toList();
	}
}

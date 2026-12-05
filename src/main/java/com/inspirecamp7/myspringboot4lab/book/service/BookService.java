package com.inspirecamp7.myspringboot4lab.book.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.inspirecamp7.myspringboot4lab.book.dto.request.BookCreateRequest;
import com.inspirecamp7.myspringboot4lab.book.dto.request.BookDetailCreateRequest;
import com.inspirecamp7.myspringboot4lab.book.dto.request.BookUpdateRequest;
import com.inspirecamp7.myspringboot4lab.book.dto.response.BookResponse;
import com.inspirecamp7.myspringboot4lab.book.entity.Book;
import com.inspirecamp7.myspringboot4lab.book.entity.BookDetail;
import com.inspirecamp7.myspringboot4lab.book.global.exception.code.ErrorCode;
import com.inspirecamp7.myspringboot4lab.book.global.exception.custom.BusinessException;
import com.inspirecamp7.myspringboot4lab.book.repository.BookRepository;

import jakarta.validation.Valid;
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

	@Transactional
	public BookResponse createBook(BookCreateRequest bookCreateRequest) {
		if (bookRepository.existsByIsbn(bookCreateRequest.isbn())) {
			throw new BusinessException(ErrorCode.ERROR_ALREADY_EXISTS_ISBN);
		}
		BookDetailCreateRequest detailRequest = bookCreateRequest.bookDetailCreateRequest();

		Book book = Book.builder()
			.title(bookCreateRequest.title())
			.author(bookCreateRequest.author())
			.isbn(bookCreateRequest.isbn())
			.price(bookCreateRequest.price())
			.publishDate(bookCreateRequest.publishDate())
			.build();
		if (detailRequest != null) {
			BookDetail detail = BookDetail.builder()
				.description(detailRequest.description())
				.language(detailRequest.language())
				.pageCount(detailRequest.pageCount())
				.publisher(detailRequest.publisher())
				.coverImageUrl(detailRequest.coverImageUrl())
				.edition(detailRequest.edition())
				.build();
			book.assignBookDetail(detail);
		}

		Book savedBook = bookRepository.save(book);
		return BookResponse.fromEntity(savedBook);
	}

	public List<BookResponse> findAllBooks() {
		return bookRepository.findAll()
			.stream()
			.map(BookResponse::fromEntity)
			.toList();
	}

	public BookResponse getBookById(Long id) {
		// Optional<Book> book = bookRepository.findById(id);
		// return book.map(BookResponse::fromEntity)
		// 	.orElseThrow(() -> new BusinessException(ErrorCode.BOOK_NOT_FOUND_BY_ID));
		return bookRepository.findById(id)
			.map(BookResponse::fromEntity)
			.orElseThrow(() -> new BusinessException(ErrorCode.BOOK_NOT_FOUND_BY_ID));
	}

	public BookResponse getBookByIsbn(String isbn) {
		// Book book = bookRepository.findBookByIsbn(isbn)
		// 	.orElseThrow(() -> new BusinessException(ErrorCode.BOOK_NOT_FOUND_BY_ISBN));
		// return BookResponse.fromEntity(book);
		return bookRepository.findByIsbnWithBookDetail(isbn)
			.map(BookResponse::fromEntity)
			.orElseThrow(() -> new BusinessException(ErrorCode.BOOK_NOT_FOUND_BY_ISBN));
	}

	public List<BookResponse> getBooksByAuthor(String author) {
		return bookRepository.findBooksByAuthor(author)
			.stream()
			.map(BookResponse::fromEntity)
			.toList();
	}

	@Transactional
	public BookResponse updateBook(Long id, BookUpdateRequest request) {
		Book book = bookRepository.findById(id)
			.orElseThrow(() -> new BusinessException(ErrorCode.BOOK_NOT_FOUND_BY_ID));
		// 바꿀수 있는게 그 뭐냐 Update(수정) - 저자(author) 와 가격(price) , 제목(title), 출판일자(publishDate) 수정합니다.
		book.update(request.title(), request.author(), request.price(), request.publishDate());
		return BookResponse.fromEntity(book);

	}

	@Transactional
	public void deleteBook(Long id) {
		Book book = bookRepository.findById(id).orElseThrow(
			() -> new BusinessException(ErrorCode.BOOK_NOT_FOUND_BY_ID)
		);
		bookRepository.deleteById(id);
	}

	public List<BookResponse> getBooksByTitle(@Valid String author) {
		return bookRepository.findBookByTitle(author)
			.stream()
			.map(BookResponse::fromEntity)
			.toList();
	}
	// 제목으로 책 검색 new
	// ISBN 중복 검사 -> 헬퍼로 뺴는것도 고려
}

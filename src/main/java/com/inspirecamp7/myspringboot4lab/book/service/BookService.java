package com.inspirecamp7.myspringboot4lab.book.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.inspirecamp7.myspringboot4lab.book.dto.request.BookCreateRequest;
import com.inspirecamp7.myspringboot4lab.book.dto.request.BookDetailCreateRequest;
import com.inspirecamp7.myspringboot4lab.book.dto.request.BookDetailPatchRequest;
import com.inspirecamp7.myspringboot4lab.book.dto.request.BookUpdateRequest;
import com.inspirecamp7.myspringboot4lab.book.dto.response.book.BookResponse;
import com.inspirecamp7.myspringboot4lab.book.dto.response.book.BookWithCountResponse;
import com.inspirecamp7.myspringboot4lab.book.entity.Book;
import com.inspirecamp7.myspringboot4lab.book.entity.BookDetail;
import com.inspirecamp7.myspringboot4lab.book.entity.Publisher;
import com.inspirecamp7.myspringboot4lab.book.global.exception.code.ErrorCode;
import com.inspirecamp7.myspringboot4lab.book.global.exception.custom.BusinessException;
import com.inspirecamp7.myspringboot4lab.book.repository.BookDetailRepository;
import com.inspirecamp7.myspringboot4lab.book.repository.BookRepository;
import com.inspirecamp7.myspringboot4lab.book.repository.PublisherRepository;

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
	private final PublisherRepository publisherRepository;
	private final BookDetailRepository bookDetailRepository;

	//TODO :새로운 도서를 생성합니다. 출판사 존재 여부와 ISBN 중복을 검증합니다
	@Transactional
	public BookResponse createBook(BookCreateRequest bookCreateRequest) {
		if (bookRepository.existsByIsbn(bookCreateRequest.isbn())) {
			throw new BusinessException(ErrorCode.ERROR_ALREADY_EXISTS_ISBN);
		}
		Publisher publisher = publisherRepository.findById(bookCreateRequest.publisherId())
			.orElseThrow(() -> new BusinessException(ErrorCode.PUBLISHER_NOT_FOUND_BY_ID));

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
		book.connectPublisher(publisher);

		Book savedBook = bookRepository.save(book);

		return BookResponse.fromEntity(savedBook);
	}

	// TODO : 모든 도서를 조회하며, 각 도서의 출판사 정보에 도서 수를 포함합니다.
	public List<BookWithCountResponse> findAllBooks() {
		return bookRepository.findAll()
			.stream()
			.map(book -> BookWithCountResponse.fromEntity(
				book,
				bookRepository.countByPublisherId(
					book.getPublisher().getId()
				)
			))
			.toList();
	}

	// TODO : ID로 특정 도서를 조회하며, 모든 관련 정보(출판사, 상세정보)를 포함합니다.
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
		return bookRepository.findByAuthorContainingIgnoreCase(author)
			.stream()
			.map(BookResponse::fromEntity)
			.toList();
	}

	// TODO : 기존 도서 정보를 수정합니다. 출판사와 ISBN 유효성을 검증합니다.
	@Transactional
	public BookResponse updateBook(Long id, BookUpdateRequest request) {
		Book book = bookRepository.findById(id)
			.orElseThrow(() -> new BusinessException(ErrorCode.BOOK_NOT_FOUND_BY_ID));
		if (request.isbn() != null
			&& !book.getIsbn().equals(request.isbn())
			&& bookRepository.existsByIsbn(request.isbn())) {

			throw new BusinessException(
				ErrorCode.ERROR_ALREADY_EXISTS_ISBN
			);
		}

		// 바꿀수 있는게 그 뭐냐 Update(수정) - 저자(author) 와 가격(price) , 제목(title), 출판일자(publishDate) 수정합니다.
		book.update(request.title(), request.author(), request.isbn(), request.price(), request.publishDate());

		return BookResponse.fromEntity(book);

	}

	@Transactional
	public void deleteBook(Long id) {
		Book book = bookRepository.findById(id).orElseThrow(
			() -> new BusinessException(ErrorCode.BOOK_NOT_FOUND_BY_ID)
		);
		bookRepository.deleteById(id);
	}

	// findByTitleContainingIgnoreCase() 이거로 바꿔야함
	public List<BookResponse> getBooksByTitle(@Valid String author) {
		return bookRepository.findByTitleContainingIgnoreCase(author)
			.stream()
			.map(BookResponse::fromEntity)
			.toList();
	}

	@Transactional
	public BookResponse updateBookDetail(
		Long id, BookDetailPatchRequest request
	) {
		Book book = bookRepository.findById(id)
			.orElseThrow(() -> new BusinessException(
				ErrorCode.BOOK_NOT_FOUND_BY_ID
			));

		// 1. 출판사 검증 및 연관관계 변경
		if (request.publisher() != null) {
			Publisher publisher = publisherRepository
				.findByName(request.publisher())
				.orElseThrow(() -> new BusinessException(
					ErrorCode.PUBLISHER_NOT_FOUND_BY_NAME
				));

			book.connectPublisher(publisher);
		}

		// 2. 기존 상세정보 조회 또는 신규 생성
		BookDetail bookDetail = bookDetailRepository.findByBookId(id)
			.orElseGet(() -> {
				BookDetail newDetail = BookDetail.builder().build();
				book.assignBookDetail(newDetail);
				return newDetail;
			});

		// 3. 상세정보 부분 수정
		bookDetail.update(
			request.description(),
			request.language(),
			request.pageCount(),
			request.publisher(),
			request.coverImageUrl(),
			request.edition()
		);

		// 4. 신규 상세정보 저장
		if (bookDetail.getId() == null) {
			bookDetailRepository.save(bookDetail);
		}

		return BookResponse.fromEntity(book);
	}

}

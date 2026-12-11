package com.inspirecamp7.myspringboot4lab.book.service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.inspirecamp7.myspringboot4lab.book.dto.request.BookCreateRequest;
import com.inspirecamp7.myspringboot4lab.book.dto.request.BookDetailCreateRequest;
import com.inspirecamp7.myspringboot4lab.book.dto.request.BookDetailPatchRequest;
import com.inspirecamp7.myspringboot4lab.book.dto.request.BookPutRequest;
import com.inspirecamp7.myspringboot4lab.book.dto.request.BookUpdateRequest;
import com.inspirecamp7.myspringboot4lab.book.dto.response.book.BookResponse;
import com.inspirecamp7.myspringboot4lab.book.dto.response.book.BookWithCountResponse;
import com.inspirecamp7.myspringboot4lab.book.entity.Book;
import com.inspirecamp7.myspringboot4lab.book.entity.BookDetail;
import com.inspirecamp7.myspringboot4lab.book.entity.Publisher;
import com.inspirecamp7.myspringboot4lab.book.global.exception.code.ErrorCode;
import com.inspirecamp7.myspringboot4lab.book.global.exception.custom.BusinessException;
import com.inspirecamp7.myspringboot4lab.book.projection.PublisherBookCount;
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

	public List<BookWithCountResponse> findAllBooks() {
		List<Book> books = bookRepository.findAllWithDetails();
		if (books.isEmpty()) {
			return List.of();
		}

		Map<Long, Long> bookCounts = bookRepository.countBooksByPublisher().stream()
			.collect(Collectors.toMap(PublisherBookCount::getPublisherId, PublisherBookCount::getBookCount));
		return books.stream()
			.map(book -> BookWithCountResponse.fromEntity(
				book,
				bookCounts.getOrDefault(book.getPublisher().getId(), 0L)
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
		Publisher publisher = book.getPublisher();
		publisher.removeBook(book);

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

	@Transactional
	public BookResponse updateBookPut(Long id, BookPutRequest request) {
		//생각 해야하는거 id 검사 id로 디테일 불러와서 널 체크 디테일 널이였으면 빌드로 생성 디테일에 퍼블리셔 들어오면 연결
		Book book = findBookOrThrow(id);

		validateIsbn(id, request.isbn());

		Publisher publisher = findPublisherOrThrow(request.publisherId());

		validatePublisherMismatch(publisher != null ? publisher : book.getPublisher(), request.bookDetail());

		book.update(
			request.title(),
			request.author(),
			request.isbn(),
			request.price(),
			request.publishDate()
		);
		if (publisher != null) {
			book.connectPublisher(publisher);
		}

		updateBookDetailHelper(book, request.bookDetail());

		return BookResponse.fromEntity(book);
	}

	////////Helper

	// 책 가져와 없으면 예외 뱉어
	private Book findBookOrThrow(Long id) {
		return bookRepository.findById(id)
			.orElseThrow(() ->
				new BusinessException(ErrorCode.BOOK_NOT_FOUND_BY_ID));
	}

	// 내가 넘긴 isbn 빼고 중복 체크해와 중복이면 예외 던져
	private void validateIsbn(Long id, String isbn) {
		if (isbn == null) {
			return;
		}

		if (bookRepository.existsByIsbnAndIdNot(isbn, id)) {
			throw new BusinessException(
				ErrorCode.ERROR_ALREADY_EXISTS_ISBN);
		}
	}

	// 출판사 조회해 없으면 예외 던져
	private Publisher findPublisherOrThrow(Long publisherId) {
		if (publisherId == null) {
			return null;
		}

		return publisherRepository.findById(publisherId)
			.orElseThrow(() ->
				new BusinessException(ErrorCode.PUBLISHER_NOT_FOUND_BY_ID));
	}

	// 출판사 정보 일치 검사 틀리면 예외 던져
	private void validatePublisherMismatch(
		Publisher publisher,
		BookDetailPatchRequest detailRequest
	) {
		if (publisher == null || detailRequest == null) {
			return;
		}

		String publisherName = detailRequest.publisher();

		if (publisherName == null) {
			return;
		}

		if (!Objects.equals(publisher.getName(), publisherName)) {
			throw new BusinessException(
				ErrorCode.PUBLISHER_NOT_MISS_MATCH);
		}
	}

	private void updateBookDetailHelper(Book book, BookDetailPatchRequest request) {
		if (request == null) {
			return;
		}

		BookDetail bookDetail = book.getBookDetail();

		if (bookDetail == null) {
			book.assignBookDetail(createBookDetail(request));
			return;
		}

		bookDetail.update(
			request.description(),
			request.language(),
			request.pageCount(),
			request.publisher(),
			request.coverImageUrl(),
			request.edition()
		);
	}

	private BookDetail createBookDetail(BookDetailPatchRequest request) {
		return BookDetail.builder()
			.description(request.description())
			.language(request.language())
			.pageCount(request.pageCount())
			.publisher(request.publisher())
			.coverImageUrl(request.coverImageUrl())
			.edition(request.edition())
			.build();
	}
}

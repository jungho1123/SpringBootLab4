//package com.inspirecamp7.myspringboot4lab.runner;
//
//import com.inspirecamp7.myspringboot4lab.book.entity.Book;
//import com.inspirecamp7.myspringboot4lab.book.repository.BookRepository;
//import jakarta.persistence.Column;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.boot.ApplicationArguments;
//import org.springframework.boot.ApplicationRunner;
//import org.springframework.context.annotation.Profile;
//import org.springframework.stereotype.Component;
//
//import java.time.LocalDate;
//import java.util.List;
//
//@Component
//@Profile("dev")
//@RequiredArgsConstructor
//@Slf4j
//public class BookDataRunner implements ApplicationRunner {
//
//    private final BookRepository bookRepository;
//
//    @Override
//    public void run(ApplicationArguments args) {
//
//        Book book1 = Book.builder()
//                .title("스프링 부트 입문")
//                .author("홍길동")
//                .isbn("9788956746425")
//                .price(30000)
//                .publishDate(LocalDate.of(2025, 5, 7))
//                .build();
//
//        Book book2 = Book.builder()
//                .title("JPA 프로그래밍")
//                .author("박둘리")
//                .isbn("9788956746432")
//                .price(35000)
//                .publishDate(LocalDate.of(2025, 4, 30))
//                .build();
//
//        bookRepository.saveAll(List.of(book1, book2));
//
//        log.info("개발 환경 초기 도서 데이터 저장 완료");
//    }
//}

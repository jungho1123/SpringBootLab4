package com.inspirecamp7.myspringboot4lab.book.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jdk.jfr.Enabled;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
@Table(name = "books")
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Book {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String title;
    @Column(nullable = false)
    private String author;
    @Column(nullable = false, unique = true,updatable = false)
    private String isbn;

    @Column(nullable = false)
    @Min(0)
    private Integer price;

    @Column(nullable = false)
    private LocalDate publishDate;



    @Builder
    public Book(String title, String author, String isbn, Integer price, LocalDate publishDate) {
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.price = price;
        this.publishDate = publishDate;
    }


}

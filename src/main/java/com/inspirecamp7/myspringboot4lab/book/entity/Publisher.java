package com.inspirecamp7.myspringboot4lab.book.entity;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Builder
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Table(name = "publisher")
public class Publisher {
	@Id
	@Column(name = "publisher_id")
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(unique = true)
	private String name;

	@Column
	private LocalDate establishedDate;

	@Column
	private String address;

	@OneToMany(fetch = FetchType.LAZY, mappedBy = "publisher", cascade = CascadeType.PERSIST)
	@Builder.Default
	private List<Book> books = new ArrayList<>();

	@Builder
	public Publisher(String name, LocalDate establishedDate, String address) {
		this.name = name;
		this.establishedDate = establishedDate;
		this.address = address;
	}

	void addBook(Book book) {
		this.books.add(book);
	}

	void removeBook(Book book) {
		this.books.remove(book);
	}

}

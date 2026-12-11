package com.inspirecamp7.myspringboot4lab.book.entity;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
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
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@NoArgsConstructor

@Table(name = "publisherId")
public class Publisher {
	@Getter
	@Id
	@Column(name = "publisher_id")
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Getter
	@Column(unique = true)
	private String name;

	@Getter
	@Column
	private LocalDate establishedDate;

	@Getter
	@Column
	private String address;

	@OneToMany(fetch = FetchType.LAZY, mappedBy = "publisher", cascade = CascadeType.PERSIST)

	private List<Book> books = new ArrayList<Book>();

	@Builder
	public Publisher(String name, LocalDate establishedDate, String address) {
		this.name = name;
		this.establishedDate = establishedDate;
		this.address = address;

	}

	public void update(String name, LocalDate establishedDate, String address) {
		if (name != null) {
			this.name = name;
		}
		if (establishedDate != null) {
			this.establishedDate = establishedDate;
		}
		if (address != null) {
			this.address = address;
		}
	}

	public List<Book> getBooks() {
		return Collections.unmodifiableList(books);
	}

	void addBook(Book book) {
		this.books.add(book);
	}

	public void removeBook(Book book) {
		this.books.remove(book);
	}

}

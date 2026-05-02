package com.bookstore.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * AGGREGATION: ProductCatalog holds a List<Book>, but Books exist independently.
 * Removing a Book from the catalog does NOT destroy the Book entity.
 * The relationship is a "has-a" with weak ownership.
 */
@Entity
@Table(name = "product_catalogs")
public class ProductCatalog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String catalogName;

    /**
     * AGGREGATION mapping: Books are NOT owned by the catalog.
     * CascadeType is intentionally omitted (no CascadeType.REMOVE)
     * so that deleting the catalog does NOT delete the books.
     */
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "catalog_books",
        joinColumns = @JoinColumn(name = "catalog_id"),
        inverseJoinColumns = @JoinColumn(name = "book_id")
    )
    private List<Book> books = new ArrayList<>();

    // --- Constructors ---
    public ProductCatalog() {}

    public ProductCatalog(String catalogName) {
        this.catalogName = catalogName;
    }

    // --- Catalog Operations ---
    public void addBook(Book book) {
        if (book != null && !books.contains(book)) {
            books.add(book);
        }
    }

    /** Removes the book from the catalog — does NOT delete the Book entity. */
    public void removeBook(Book book) {
        books.remove(book);
    }

    public Optional<Book> findBookByIsbn(String isbn) {
        return books.stream()
                .filter(b -> b.getIsbn().equalsIgnoreCase(isbn))
                .findFirst();
    }

    public Optional<Book> findBookByTitle(String title) {
        return books.stream()
                .filter(b -> b.getTitle().equalsIgnoreCase(title))
                .findFirst();
    }

    // --- Getters & Setters ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCatalogName() { return catalogName; }
    public void setCatalogName(String catalogName) { this.catalogName = catalogName; }

    public List<Book> getBooks() { return books; }
    public void setBooks(List<Book> books) { this.books = books; }
}
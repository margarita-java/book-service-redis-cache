package com.example.redis.service;

import com.example.redis.model.Book;
import com.example.redis.model.Category;
import com.example.redis.repository.BookRepository;
import com.example.redis.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BookService {

    private final BookRepository bookRepository;
    private final CategoryRepository categoryRepository;

    public BookService(BookRepository bookRepository,
                       CategoryRepository categoryRepository) {
        this.bookRepository = bookRepository;
        this.categoryRepository = categoryRepository;
    }

    @Cacheable(value = "bookCache", key = "#title + ':' + #author")
    public Book findByTitleAndAuthor(String title, String author) {
        return bookRepository.findByTitleAndAuthor(title, author)
                .orElse(null);
    }

    @Cacheable(value = "booksByCategoryCache", key = "#categoryName")
    public List<Book> findByCategory(String categoryName) {
        return bookRepository.findByCategory_Name(categoryName);
    }

    @Transactional
    @CacheEvict(value = {"bookCache", "booksByCategoryCache"}, allEntries = true)
    public Book createBook(Book book) {
        // Проверка существующей категории
        Category category = categoryRepository.findByName(book.getCategory().getName())
                .orElse(book.getCategory());
        book.setCategory(category);
        return bookRepository.save(book);
    }

    @Transactional
    @CacheEvict(value = {"bookCache", "booksByCategoryCache"}, allEntries = true)
    public Book updateBook(Long id, Book updatedBook) {
        Book book = bookRepository.findById(id).orElseThrow();
        book.setTitle(updatedBook.getTitle());
        book.setAuthor(updatedBook.getAuthor());

        Category category = categoryRepository.findByName(updatedBook.getCategory().getName())
                .orElse(updatedBook.getCategory());
        book.setCategory(category);

        return bookRepository.save(book);
    }

    @Transactional
    @CacheEvict(value = {"bookCache", "booksByCategoryCache"}, allEntries = true)
    public void deleteBook(Long id) {
        bookRepository.deleteById(id);
    }
}

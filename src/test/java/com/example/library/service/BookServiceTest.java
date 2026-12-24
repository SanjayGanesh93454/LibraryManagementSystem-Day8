
package com.example.library.service;

import com.example.library.entity.Book;
import com.example.library.repository.BookRepository;
import com.example.library.exception.BookNotFoundException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private BookService bookService;

    private Book book;

    @BeforeEach
    void setUp() {
        book = new Book(
                "Java Programming",
                "James Gosling",
                "ISBN101",
                10,
                8
        );
    }

    @Test
    void testAddBook() {

        when(bookRepository.existsByIsbn("ISBN101"))
                .thenReturn(false);

        when(bookRepository.save(book))
                .thenReturn(book);

        Book result = bookService.addBook(book);

        assertNotNull(result);
        assertEquals("Java Programming", result.getTitle());

        verify(bookRepository).save(book);
    }

    @Test
    void testDuplicateBook() {

        when(bookRepository.existsByIsbn("ISBN101"))
                .thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> bookService.addBook(book));

        verify(bookRepository, never()).save(any(Book.class));
    }

    @Test
    void testGetAllBooks() {

        when(bookRepository.findAll())
                .thenReturn(List.of(book));

        List<Book> result = bookService.getAllBooks();

        assertEquals(1, result.size());
    }

    @Test
    void testGetBookById() {

        when(bookRepository.findById(1L))
                .thenReturn(Optional.of(book));

        Book result = bookService.getBookById(1L);

        assertNotNull(result);
        assertEquals("Java Programming", result.getTitle());
    }

    @Test
    void testBookNotFound() {

        when(bookRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(BookNotFoundException.class,
                () -> bookService.getBookById(99L));
    }

    @Test
    void testSearchBooks() {

        when(bookRepository.searchBooks("Java"))
                .thenReturn(List.of(book));

        List<Book> result = bookService.searchBooks("Java");

        assertEquals(1, result.size());
    }

    @Test
    void testAvailableBooks() {

        when(bookRepository.findAvailableBooks())
                .thenReturn(List.of(book));

        List<Book> result = bookService.getAvailableBooks();

        assertFalse(result.isEmpty());
    }

    @Test
    void testCountAvailableBooks() {

        when(bookRepository.countAvailableBooks())
                .thenReturn(8L);

        long result = bookService.countAvailableBooks();

        assertEquals(8L, result);
    }

    @Test
    void testInvalidQuantity() {

        book.setQuantity(0);

        assertThrows(IllegalArgumentException.class,
                () -> bookService.addBook(book));

        verify(bookRepository, never()).save(any(Book.class));
    }

    @Test
    void testInvalidAvailableQuantity() {

        book.setAvailableQuantity(15);

        assertThrows(IllegalArgumentException.class,
                () -> bookService.addBook(book));

        verify(bookRepository, never()).save(any(Book.class));
    }

    @Test
    void testDeleteBook() {

        when(bookRepository.findById(1L))
                .thenReturn(Optional.of(book));

        assertDoesNotThrow(() -> bookService.deleteBook(1L));

        verify(bookRepository).delete(book);
    }

    @Test
    void testInvalidSearch() {

        assertThrows(IllegalArgumentException.class,
                () -> bookService.searchBooks(""));

        verify(bookRepository, never()).searchBooks(anyString());
    }
}

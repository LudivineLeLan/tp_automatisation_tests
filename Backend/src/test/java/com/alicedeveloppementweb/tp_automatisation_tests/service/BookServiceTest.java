package com.alicedeveloppementweb.tp_automatisation_tests.service;

import com.alicedeveloppementweb.tp_automatisation_tests.model.Book;
import com.alicedeveloppementweb.tp_automatisation_tests.repository.BookRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository repository;

    @InjectMocks
    private BookService service;

    @Test
    void should_create_book() {
        // ARRANGE
        Book book = new Book(null, "1984", "Orwell", 1948);

        // ACT
        when(repository.save(book)).thenReturn(
                new Book(1L, "1984", "Orwell", 1948)
        );

        Book saved = service.create(book);

        // ASSERT
        assertNotNull(saved.getId());
        assertEquals("1984", saved.getTitre());
        verify(repository).save(book);
    }

    @Test
    void should_update_book() {
        // ARRANGE
        Book book = new Book(99L, "1984", "Orwell", 1948);

        // ACT
        when(repository.save(book)).thenReturn(book);

        Book updated = service.update(1L, book);

        // ASSERT
        assertEquals(1L, updated.getId());
        assertEquals("1984", updated.getTitre());
        verify(repository).save(book);
    }

    @Test
    void should_get_book_by_id() {
        // ARRANGE
        Book book = new Book(1L, "1984", "Orwell", 1948);

        // ACT
        when(repository.findById(1L)).thenReturn(java.util.Optional.of(book));

        Book found = service.getById(1L);

        // ASSERT
        assertNotNull(found);
        assertEquals("1984", found.getTitre());
        verify(repository).findById(1L);
    }

    @Test
    void should_get_all_books() {
        // ARRANGE
        Book book1 = new Book(1L, "1984", "Orwell", 1948);
        Book book2 = new Book(2L, "Dune", "Frank Herbert", 1965);

        // ACT
        when(repository.findAll()).thenReturn(java.util.List.of(book1, book2));

        java.util.List<Book> books = service.getAll();

        // ASSERT
        assertEquals(2, books.size());
        verify(repository).findAll();
    }

    @Test
    void should_delete_book() {
        // ARRANGE
        Long bookId = 1L;

        // ACT
        service.delete(bookId);

        // ASSERT
        verify(repository).deleteById(bookId);
    }
}

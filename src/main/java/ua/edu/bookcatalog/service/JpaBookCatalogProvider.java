package ua.edu.bookcatalog.service;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;
import ua.edu.bookcatalog.model.Book;
import ua.edu.bookcatalog.model.NewBookRequest;
import ua.edu.bookcatalog.repository.BookRepository;

@Component
public class JpaBookCatalogProvider implements BookCatalogProvider {

    private final BookRepository bookRepository;

    public JpaBookCatalogProvider(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @Override
    public List<Book> findAll() {
        return bookRepository.findAll();
    }

    @Override
    public Optional<Book> findById(long id) {
        return bookRepository.findById(id);
    }

    @Override
    public List<Book> findByAuthor(String author) {
        return bookRepository.findByAuthorContainingIgnoreCase(author);
    }

    @Override
    public Book add(NewBookRequest request) {
        Book book = new Book(request.title(), request.author(), request.year(), request.description());
        return bookRepository.save(book);
    }

    @Override
    public Optional<Book> update(long id, NewBookRequest request) {
        return bookRepository.findById(id)
                .map(book -> {
                    book.setTitle(request.title());
                    book.setAuthor(request.author());
                    book.setYear(request.year());
                    book.setDescription(request.description());
                    return bookRepository.save(book);
                });
    }

    @Override
    public boolean deleteById(long id) {
        if (!bookRepository.existsById(id)) {
            return false;
        }
        bookRepository.deleteById(id);
        return true;
    }
}

package ua.edu.bookcatalog.service;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import ua.edu.bookcatalog.model.Book;
import ua.edu.bookcatalog.model.NewBookRequest;

@Service
public class BookCatalogService {

    private final BookCatalogProvider bookCatalogProvider;

    public BookCatalogService(BookCatalogProvider bookCatalogProvider) {
        this.bookCatalogProvider = bookCatalogProvider;
    }

    public List<Book> findAll() {
        return bookCatalogProvider.findAll();
    }

    public Optional<Book> findById(long id) {
        return bookCatalogProvider.findById(id);
    }

    public List<Book> findByAuthor(String author) {
        if (author == null || author.isBlank()) {
            throw new IllegalArgumentException("Параметр author не може бути порожнім.");
        }
        return bookCatalogProvider.findByAuthor(author.trim());
    }

    public Book add(NewBookRequest request) {
        return bookCatalogProvider.add(normalize(request));
    }

    public Optional<Book> update(long id, NewBookRequest request) {
        return bookCatalogProvider.update(id, normalize(request));
    }

    private NewBookRequest normalize(NewBookRequest request) {
        if (request == null
                || request.title() == null || request.title().isBlank()
                || request.author() == null || request.author().isBlank()
                || request.year() <= 0
                || request.description() == null || request.description().isBlank()) {
            throw new IllegalArgumentException(
                    "Потрібно вказати назву, автора, додатний рік видання та опис книги.");
        }

        NewBookRequest normalizedRequest = new NewBookRequest(
                request.title().trim(),
                request.author().trim(),
                request.year(),
                request.description().trim()
        );
        return normalizedRequest;
    }

    public boolean deleteById(long id) {
        return bookCatalogProvider.deleteById(id);
    }
}

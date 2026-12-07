package ua.edu.bookcatalog.service;

import java.util.List;
import java.util.Optional;
import ua.edu.bookcatalog.model.Book;
import ua.edu.bookcatalog.model.NewBookRequest;

public interface BookCatalogProvider {
    List<Book> findAll();

    Optional<Book> findById(long id);

    List<Book> findByAuthor(String author);

    Book add(NewBookRequest request);

    Optional<Book> update(long id, NewBookRequest request);

    boolean deleteById(long id);
}

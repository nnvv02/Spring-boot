package ua.edu.bookcatalog.service;

import java.util.List;
import org.springframework.stereotype.Service;
import ua.edu.bookcatalog.model.Book;

@Service
public class BookCatalogService {

    private final BookCatalogProvider bookCatalogProvider;

    public BookCatalogService(BookCatalogProvider bookCatalogProvider) {
        this.bookCatalogProvider = bookCatalogProvider;
    }

    public List<Book> findAll() {
        return bookCatalogProvider.findAll();
    }
}

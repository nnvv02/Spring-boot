package ua.edu.bookcatalog.service;

import java.util.List;
import ua.edu.bookcatalog.model.Book;

public interface BookCatalogProvider {
    List<Book> findAll();
}

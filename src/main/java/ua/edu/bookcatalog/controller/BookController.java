package ua.edu.bookcatalog.controller;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import ua.edu.bookcatalog.model.Book;
import ua.edu.bookcatalog.service.BookCatalogService;

@RestController
public class BookController {

    private final BookCatalogService bookCatalogService;

    public BookController(BookCatalogService bookCatalogService) {
        this.bookCatalogService = bookCatalogService;
    }

    @GetMapping(value = "/api/books", produces = "application/json;charset=UTF-8")
    public List<Book> getBooks() {
        return bookCatalogService.findAll();
    }
}

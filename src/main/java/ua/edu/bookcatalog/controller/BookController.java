package ua.edu.bookcatalog.controller;

import java.net.URI;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ua.edu.bookcatalog.model.Book;
import ua.edu.bookcatalog.model.NewBookRequest;
import ua.edu.bookcatalog.service.BookCatalogService;

@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookCatalogService bookCatalogService;

    public BookController(BookCatalogService bookCatalogService) {
        this.bookCatalogService = bookCatalogService;
    }

    @GetMapping(produces = "application/json;charset=UTF-8")
    public List<Book> getBooks() {
        return bookCatalogService.findAll();
    }

    @GetMapping(value = "/search", produces = "application/json;charset=UTF-8")
    public List<Book> searchBooksByAuthor(@RequestParam String author) {
        return bookCatalogService.findByAuthor(author);
    }

    @GetMapping(value = "/{id}", produces = "application/json;charset=UTF-8")
    public ResponseEntity<Book> getBook(@PathVariable long id) {
        return bookCatalogService.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping(consumes = "application/json", produces = "application/json;charset=UTF-8")
    public ResponseEntity<Book> addBook(@RequestBody NewBookRequest request) {
        Book book = bookCatalogService.add(request);
        return ResponseEntity.created(URI.create("/api/books/" + book.id())).body(book);
    }

    @PutMapping(value = "/{id}", consumes = "application/json",
            produces = "application/json;charset=UTF-8")
    public ResponseEntity<Book> updateBook(
            @PathVariable long id,
            @RequestBody NewBookRequest request) {
        return bookCatalogService.update(id, request)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(@PathVariable long id) {
        if (!bookCatalogService.deleteById(id)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}

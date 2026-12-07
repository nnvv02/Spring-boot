package ua.edu.bookcatalog.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import ua.edu.bookcatalog.model.Book;

public interface BookRepository extends JpaRepository<Book, Long> {

    List<Book> findByAuthorContainingIgnoreCase(String author);
}

package ua.edu.bookcatalog.service;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Component;
import ua.edu.bookcatalog.model.Book;
import ua.edu.bookcatalog.model.NewBookRequest;

@Component
public class InMemoryBookCatalogProvider implements BookCatalogProvider {

    private final ConcurrentSkipListMap<Long, Book> books = new ConcurrentSkipListMap<>();
    private final AtomicLong nextId = new AtomicLong();

    public InMemoryBookCatalogProvider() {
        List<Book> initialBooks = List.of(
                new Book(1, "Кобзар", "Тарас Шевченко", 1840, "Збірка поетичних творів Тараса Шевченка."),
                new Book(2, "Лісова пісня", "Леся Українка", 1911, "Драма-феєрія про кохання, природу та свободу."),
                new Book(3, "Тигролови", "Іван Багряний", 1944, "Пригодницький роман про втечу та виживання в тайзі."),
                new Book(4, "Місто", "Валер'ян Підмогильний", 1928, "Роман про становлення митця в великому місті."),
                new Book(5, "Захар Беркут", "Іван Франко", 1883, "Історична повість про героїзм карпатських общинників."),
                new Book(6, "Тіні забутих предків", "Михайло Коцюбинський", 1911, "Романтична повість про гуцульське життя та кохання."),
                new Book(7, "Чорна рада", "Пантелеймон Куліш", 1857, "Перший український історичний роман."),
                new Book(8, "Украдене щастя", "Іван Франко", 1893, "Драма про зруйноване кохання та людські трагедії."),
                new Book(9, "Кайдашева сім'я", "Іван Нечуй-Левицький", 1879, "Соціально побутова повість про життя української сім'ї."),
                new Book(10, "Сто тисяч", "Іван Карпенко-Карий", 1889, "Комедія про прагнення до багатства та людську жадібність.")
        );
        initialBooks.forEach(book -> books.put(book.id(), book));
        nextId.set(initialBooks.size());
    }

    @Override
    public List<Book> findAll() {
        return List.copyOf(books.values());
    }

    @Override
    public Optional<Book> findById(long id) {
        return Optional.ofNullable(books.get(id));
    }

    @Override
    public List<Book> findByAuthor(String author) {
        String normalizedAuthor = author.toLowerCase(Locale.ROOT);
        return books.values().stream()
                .filter(book -> book.author().toLowerCase(Locale.ROOT).contains(normalizedAuthor))
                .toList();
    }

    @Override
    public Book add(NewBookRequest request) {
        long id = nextId.incrementAndGet();
        Book book = new Book(id, request.title(), request.author(), request.year(), request.description());
        books.put(id, book);
        return book;
    }

    @Override
    public boolean deleteById(long id) {
        return books.remove(id) != null;
    }
}

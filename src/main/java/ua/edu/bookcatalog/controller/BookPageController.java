package ua.edu.bookcatalog.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import ua.edu.bookcatalog.model.BookForm;
import ua.edu.bookcatalog.model.NewBookRequest;
import ua.edu.bookcatalog.service.BookCatalogService;

@Controller
public class BookPageController {

    private final BookCatalogService bookCatalogService;

    public BookPageController(BookCatalogService bookCatalogService) {
        this.bookCatalogService = bookCatalogService;
    }

    @GetMapping("/books")
    public String listBooks(Model model) {
        model.addAttribute("books", bookCatalogService.findAll());
        return "books";
    }

    @GetMapping("/books/add")
    public String showAddBookForm(Model model) {
        model.addAttribute("book", new BookForm());
        return "book-form";
    }

    @PostMapping("/books")
    public String addBook(
            @ModelAttribute("book") BookForm form,
            BindingResult bindingResult) {
        validate(form, bindingResult);
        if (bindingResult.hasErrors()) {
            return "book-form";
        }

        bookCatalogService.add(new NewBookRequest(
                form.getTitle(),
                form.getAuthor(),
                form.getYear(),
                form.getDescription()
        ));
        return "redirect:/books";
    }

    private void validate(BookForm form, BindingResult bindingResult) {
        if (form.getTitle() == null || form.getTitle().isBlank()) {
            bindingResult.rejectValue("title", "book.title.required");
        }
        if (form.getAuthor() == null || form.getAuthor().isBlank()) {
            bindingResult.rejectValue("author", "book.author.required");
        }
        if (form.getYear() <= 0) {
            bindingResult.rejectValue("year", "book.year.positive");
        }
        if (form.getDescription() == null || form.getDescription().isBlank()) {
            bindingResult.rejectValue("description", "book.description.required");
        }
    }
}

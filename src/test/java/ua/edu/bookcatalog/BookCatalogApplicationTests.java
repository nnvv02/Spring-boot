package ua.edu.bookcatalog;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class BookCatalogApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void servesTheApplicationInformationPage() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(forwardedUrl("index.html"));
    }

    @Test
    void servesTheBookCatalogPage() throws Exception {
        mockMvc.perform(get("/books.html"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("id=\"book-list\"")))
                .andExpect(content().string(containsString("/js/app.js")));
    }

    @Test
    void exposesBoundApplicationProperties() throws Exception {
        mockMvc.perform(get("/api/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Book Catalog"))
                .andExpect(jsonPath("$.version").value("1.0.0"))
                .andExpect(jsonPath("$.author").value("Nekrasov Mykyta"))
                .andExpect(jsonPath("$.description").value("Онлайн книгарня"))
                .andExpect(jsonPath("$.environment").value("За замовчуванням"))
                .andExpect(jsonPath("$.serverPort").value(8082))
                .andExpect(jsonPath("$.activeProfiles[0]").value("default"));
    }

    @Test
    void exposesBooksFromTheCatalogService() throws Exception {
        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(10))
                .andExpect(jsonPath("$[0].title").isNotEmpty())
                .andExpect(jsonPath("$[1].author").isNotEmpty());
    }
}

package ua.edu.bookcatalog;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:book-catalog-tests;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
class BookCatalogApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void advanceBookIdentitySequencePastSeedData() {
        jdbcTemplate.execute("ALTER TABLE books ALTER COLUMN id RESTART WITH 100");
    }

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
    void rendersTheServerSideCatalogAndChangesLocale() throws Exception {
        MockHttpSession session = new MockHttpSession();

        mockMvc.perform(get("/books").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Каталог книг")))
                .andExpect(content().string(containsString("Кобзар")));

        mockMvc.perform(get("/books").param("lang", "en").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Book Catalog")))
                .andExpect(content().string(containsString("Add a book")));

        mockMvc.perform(get("/books/add").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Book title")))
                .andExpect(content().string(containsString("placeholder=\"Add a title\"")))
                .andExpect(content().string(containsString("placeholder=\"Add an author\"")))
                .andExpect(content().string(containsString("Save")));
    }

    @Test
    @Transactional
    void addsBooksThroughTheServerRenderedForm() throws Exception {
        mockMvc.perform(post("/books")
                        .param("title", "Книга з форми")
                        .param("author", "Автор форми")
                        .param("year", "2024")
                        .param("description", "Додано через Thymeleaf-форму.")
                        .with(httpBasic("user", "user123"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", "/books"));

        mockMvc.perform(get("/books"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Книга з форми")));
    }

    @Test
    void showsLocalizedValidationErrorsForInvalidFormData() throws Exception {
        mockMvc.perform(post("/books")
                        .param("title", " ")
                        .param("author", "Автор")
                        .param("year", "0")
                        .param("description", "Опис")
                        .with(httpBasic("user", "user123"))
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Вкажіть назву книги.")))
                .andExpect(content().string(containsString(
                        "Рік видання має бути додатним числом.")));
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
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].title").isNotEmpty())
                .andExpect(jsonPath("$[1].author").isNotEmpty());
    }

    @Test
    void allowsAnonymousReadsButRequiresAuthenticationForWrites() throws Exception {
        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Книга",
                                  "author": "Автор",
                                  "year": 2025,
                                  "description": "Опис"
                                }
                                """))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/books")
                        .with(httpBasic("user", "wrong-password"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Книга",
                                  "author": "Автор",
                                  "year": 2025,
                                  "description": "Опис"
                                }
                                """))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(put("/api/books/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Книга",
                                  "author": "Автор",
                                  "year": 2025,
                                  "description": "Опис"
                                }
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void returnsCurrentUsernameAndRolesWithoutCredentials() throws Exception {
        mockMvc.perform(get("/api/me"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/me").with(httpBasic("user", "user123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("user"))
                .andExpect(jsonPath("$.roles[0]").value("USER"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void retrievesABookByIdAndReturnsNotFoundForUnknownIds() throws Exception {
        mockMvc.perform(get("/api/books/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Кобзар"));

        mockMvc.perform(get("/api/books/9999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void searchesBooksByAuthorIgnoringCase() throws Exception {
        mockMvc.perform(get("/api/books/search").param("author", "іван франко"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].author").value("Іван Франко"));
    }

    @Test
    void createsReadsUpdatesAndDeletesABookAccordingToRoles() throws Exception {
        String requestBody = """
                {
                  "title": "Тестова книга",
                  "author": "Тестовий автор",
                  "year": 2025,
                  "description": "Книга для перевірки API."
                }
                """;

        MvcResult createResult = mockMvc.perform(post("/api/books")
                        .with(httpBasic("user", "user123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.title").value("Тестова книга"))
                .andReturn();

        long id = objectMapper.readTree(createResult.getResponse().getContentAsString())
                .get("id")
                .asLong();

        mockMvc.perform(get("/api/books/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.author").value("Тестовий автор"));

        mockMvc.perform(put("/api/books/{id}", id)
                        .with(httpBasic("user", "user123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Оновлена книга",
                                  "author": "Інший автор",
                                  "year": 2026,
                                  "description": "Оновлений опис."
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Оновлена книга"))
                .andExpect(jsonPath("$.year").value(2026));

        mockMvc.perform(delete("/api/books/{id}", id)
                        .with(httpBasic("user", "user123")))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/api/books/{id}", id))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(delete("/api/books/{id}", id)
                        .with(httpBasic("admin", "admin123")))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        mockMvc.perform(get("/api/books/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void rejectsBooksWithMissingRequiredFields() throws Exception {
        mockMvc.perform(post("/api/books")
                        .with(httpBasic("user", "user123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": " ",
                                  "author": "Тестовий автор",
                                  "year": 2025,
                                  "description": "Опис"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").isNotEmpty());
    }
}

async function loadAppInfo() {
    try {
        const response = await fetch("/api/info");
        if (!response.ok) {
            throw new Error(`App info request failed with status ${response.status}`);
        }

        const info = await response.json();
        document.querySelector("#app-name").textContent = info.name;
        document.querySelector("#app-description").textContent = info.description;
        document.querySelector("#app-author").textContent = info.author;
        document.querySelector("#app-environment").textContent = info.environment;
    } catch (error) {
        console.error("Could not load application information.", error);
        document.querySelector("#info-error").hidden = false;
        document.querySelector("#app-author").textContent = "Недоступно";
        document.querySelector("#app-environment").textContent = "Недоступно";
    }
}

function createBookCard(book) {
    const article = document.createElement("article");
    article.className = "book-card";

    const title = document.createElement("h2");
    title.textContent = book.title;

    const author = document.createElement("p");
    author.className = "book-author";
    author.textContent = book.author;

    const year = document.createElement("p");
    year.className = "book-year";
    year.textContent = `Рік видання: ${book.year}`;

    const description = document.createElement("p");
    description.textContent = book.description;

    article.append(title, author, year, description);
    return article;
}

async function loadBooks() {
    const bookList = document.querySelector("#book-list");
    const loadingMessage = document.querySelector("#books-loading");

    try {
        const response = await fetch("/api/books");
        if (!response.ok) {
            throw new Error(`Books request failed with status ${response.status}`);
        }

        const books = await response.json();
        loadingMessage.remove();
        books.forEach((book) => bookList.append(createBookCard(book)));
    } catch (error) {
        console.error("Could not load the book catalog.", error);
        loadingMessage.remove();
        document.querySelector("#books-error").hidden = false;
    }
}

if (document.querySelector("#app-name")) {
    loadAppInfo();
}

if (document.querySelector("#book-list")) {
    loadBooks();
}

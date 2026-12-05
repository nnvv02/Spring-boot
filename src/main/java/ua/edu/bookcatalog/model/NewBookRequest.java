package ua.edu.bookcatalog.model;

public record NewBookRequest(String title, String author, int year, String description) {
}

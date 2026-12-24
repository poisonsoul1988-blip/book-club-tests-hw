package models.clubs;

public record CreateClubWithoutBookTitleBodyModel(
        String bookAuthors,
        Integer publicationYear,
        String description,
        String telegramChatLink) {
}

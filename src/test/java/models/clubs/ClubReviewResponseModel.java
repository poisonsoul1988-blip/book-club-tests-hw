package models.clubs;

public record ClubReviewResponseModel(
        Integer id,
        Integer club,
        ClubReviewUserResponseModel user,
        String review,
        Integer assessment,
        Integer readPages,
        String created,
        String modified) {
}

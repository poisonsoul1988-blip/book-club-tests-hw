package tests.apitests;

import api.ClubsApiClient;
import models.clubs.ClubResponseModel;
import models.clubs.ClubsResponseModel;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class GetClubsTests extends TestBase {

    private final ClubsApiClient api = new ClubsApiClient();

    @Test
    public void successfulGetClubsTest() {
        ClubsResponseModel clubsResponse = api.getClubs();

        assertThat(clubsResponse.count()).isGreaterThan(0);
        assertThat(clubsResponse.previous()).isNull();
        assertThat(clubsResponse.next()).contains("page=2");
        assertThat(clubsResponse.results()).isNotEmpty();

        assertThat(clubsResponse.results()).allSatisfy(club -> {
            assertThat(club.id()).isGreaterThan(0);
            assertThat(club.bookTitle()).isNotBlank();
            assertThat(club.bookAuthors()).isNotBlank();
            assertThat(club.publicationYear()).isGreaterThan(0);
            assertThat(club.description()).isNotBlank();
            assertThat(club.telegramChatLink()).isNotBlank();
            assertThat(club.owner()).isGreaterThan(0);
            assertThat(club.members()).isNotEmpty().contains(club.owner());
            assertThat(club.created()).isNotBlank();

            assertThat(club.reviews()).allSatisfy(review -> {
                assertThat(review.id()).isGreaterThan(0);
                assertThat(review.club()).isEqualTo(club.id());
                assertThat(review.user().id()).isGreaterThan(0);
                assertThat(review.user().username()).isNotBlank();
                assertThat(review.assessment()).isBetween(1, 5);
                assertThat(review.readPages()).isGreaterThanOrEqualTo(0);
                assertThat(review.created()).isNotBlank();
            });
        });
    }

    @Test
    public void searchClubsByTitleTest() {
        String searchQuery = "GURU-QA Of Mice and Men";

        ClubsResponseModel searchResponse = api.searchClubs(searchQuery);

        assertThat(searchResponse.count()).isEqualTo(1);
        assertThat(searchResponse.next()).isNull();
        assertThat(searchResponse.previous()).isNull();
        assertThat(searchResponse.results()).hasSize(1);

        ClubResponseModel club = searchResponse.results().getFirst();

        assertThat(club.id()).isGreaterThan(0);
        assertThat(club.bookTitle()).isEqualTo(searchQuery);
    }
}

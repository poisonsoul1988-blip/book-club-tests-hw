package api;

import io.restassured.specification.RequestSpecification;
import models.clubs.ClubAccessDeniedResponseModel;
import models.clubs.ClubNotFoundResponseModel;
import models.clubs.ClubResponseModel;
import models.clubs.ClubsResponseModel;
import models.clubs.CreateClubBodyModel;
import models.clubs.CreateClubWithoutBookTitleBodyModel;
import models.clubs.InvalidTelegramChatLinkClubResponseModel;
import models.clubs.MissingBookTitleClubResponseModel;
import models.clubs.UpdateClubBodyModel;

import static io.restassured.RestAssured.given;
import static specs.clubs.ClubsSpec.deleteClubForbiddenResponseSpec;
import static specs.clubs.ClubsSpec.deleteClubNotFoundResponseSpec;
import static specs.clubs.ClubsSpec.clubsRequestSpec;
import static specs.clubs.ClubsSpec.getClubNotFoundResponseSpec;
import static specs.clubs.ClubsSpec.invalidTelegramChatLinkUpdateClubResponseSpec;
import static specs.clubs.ClubsSpec.missingBookTitleCreateClubResponseSpec;
import static specs.clubs.ClubsSpec.successfulClubsResponseSpec;
import static specs.clubs.ClubsSpec.successfulCreateClubResponseSpec;
import static specs.clubs.ClubsSpec.successfulDeleteClubResponseSpec;
import static specs.clubs.ClubsSpec.successfulUpdateClubResponseSpec;

public class ClubsApiClient {

    public ClubsResponseModel getClubs() {
        return given(clubsRequestSpec)
                .when()
                .get("/clubs/")
                .then()
                .spec(successfulClubsResponseSpec)
                .extract()
                .as(ClubsResponseModel.class);
    }

    public ClubsResponseModel searchClubs(String searchQuery) {
        return given(clubsRequestSpec)
                .queryParam("search", searchQuery)
                .when()
                .get("/clubs/")
                .then()
                .spec(successfulClubsResponseSpec)
                .extract()
                .as(ClubsResponseModel.class);
    }

    public ClubResponseModel createClub(CreateClubBodyModel clubData, String accessToken) {
        return given(clubsRequestSpec)
                .header("Authorization", "Bearer " + accessToken)
                .body(clubData)
                .when()
                .post("/clubs/")
                .then()
                .spec(successfulCreateClubResponseSpec)
                .extract()
                .as(ClubResponseModel.class);
    }

    public MissingBookTitleClubResponseModel createClubWithMissingBookTitle(
            CreateClubWithoutBookTitleBodyModel clubData, String accessToken) {
        return given(clubsRequestSpec)
                .header("Authorization", "Bearer " + accessToken)
                .body(clubData)
                .when()
                .post("/clubs/")
                .then()
                .spec(missingBookTitleCreateClubResponseSpec)
                .extract()
                .as(MissingBookTitleClubResponseModel.class);
    }

    public ClubResponseModel updateClub(
            UpdateClubBodyModel clubData, int clubId, String accessToken) {
        return given(clubsRequestSpec)
                .header("Authorization", "Bearer " + accessToken)
                .body(clubData)
                .when()
                .put("/clubs/" + clubId + "/")
                .then()
                .spec(successfulUpdateClubResponseSpec)
                .extract()
                .as(ClubResponseModel.class);
    }

    public InvalidTelegramChatLinkClubResponseModel updateClubWithInvalidTelegramChatLink(
            UpdateClubBodyModel clubData, int clubId, String accessToken) {
        return given(clubsRequestSpec)
                .header("Authorization", "Bearer " + accessToken)
                .body(clubData)
                .when()
                .put("/clubs/" + clubId + "/")
                .then()
                .spec(invalidTelegramChatLinkUpdateClubResponseSpec)
                .extract()
                .as(InvalidTelegramChatLinkClubResponseModel.class);
    }

    public void deleteClub(int clubId, String accessToken) {
        given(clubsRequestSpec)
                .header("Authorization", "Bearer " + accessToken)
                .when()
                .delete("/clubs/" + clubId + "/")
                .then()
                .spec(successfulDeleteClubResponseSpec);
    }

    public ClubNotFoundResponseModel getClubAfterDeletion(int clubId, String accessToken) {
        return given(clubsRequestSpec)
                .header("Authorization", "Bearer " + accessToken)
                .when()
                .get("/clubs/" + clubId + "/")
                .then()
                .spec(getClubNotFoundResponseSpec)
                .extract()
                .as(ClubNotFoundResponseModel.class);
    }

    public ClubNotFoundResponseModel deleteNonExistingClub(long clubId, String accessToken) {
        RequestSpecification request = given(clubsRequestSpec);
        if (accessToken != null) {
            request = request.header("Authorization", "Bearer " + accessToken);
        }

        return request
                .when()
                .delete("/clubs/" + clubId + "/")
                .then()
                .spec(deleteClubNotFoundResponseSpec)
                .extract()
                .as(ClubNotFoundResponseModel.class);
    }

    public ClubAccessDeniedResponseModel deleteClubWithoutPermission(int clubId, String accessToken) {
        return given(clubsRequestSpec)
                .header("Authorization", "Bearer " + accessToken)
                .when()
                .delete("/clubs/" + clubId + "/")
                .then()
                .spec(deleteClubForbiddenResponseSpec)
                .extract()
                .as(ClubAccessDeniedResponseModel.class);
    }
}

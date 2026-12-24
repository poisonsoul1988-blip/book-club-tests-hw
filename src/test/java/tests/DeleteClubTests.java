package tests;

import api.AuthApiClient;
import api.ClubsApiClient;
import api.RegistrationApiClient;
import models.clubs.ClubAccessDeniedResponseModel;
import models.clubs.ClubNotFoundResponseModel;
import models.clubs.ClubResponseModel;
import models.clubs.CreateClubBodyModel;
import models.login.LoginBodyModel;
import models.registration.RegistrationBodyModel;
import net.datafaker.Faker;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;

public class DeleteClubTests extends TestBase {

    String accessToken;
    String username;
    String password;
    Integer clubId;

    private final RegistrationApiClient registrationApi = new RegistrationApiClient();
    private final AuthApiClient loginApi = new AuthApiClient();
    private final ClubsApiClient clubsApi = new ClubsApiClient();

    @Test
    public void successfulDeleteClubTest() {
        Faker faker = new Faker();
        username = faker.name().firstName() + System.currentTimeMillis();
        password = faker.name().firstName();

        step("New user registration", () -> {
            registrationApi.registration(new RegistrationBodyModel(username, password));
        });

        accessToken = step("Login by created user", () ->
                loginApi.loginAndGetAccessToken(new LoginBodyModel(username, password)));

        step("Club creating for delete", () -> {
            CreateClubBodyModel clubData = new CreateClubBodyModel(
                    faker.book().title() + " " + System.currentTimeMillis(),
                    faker.book().author(),
                    faker.number().numberBetween(1800, 2026),
                    faker.lorem().sentence(),
                    "https://t.me/test_chat_" + UUID.randomUUID().toString().substring(0, 8));

            ClubResponseModel clubResponse = clubsApi.createClub(clubData, accessToken);
            clubId = clubResponse.id();
        });

        step("Club deleting", () -> {
            clubsApi.deleteClub(clubId, accessToken);
        });

        step("Check deleted club by GET request", () -> {
            String expectedNotFoundDetail = "No Club matches the given query.";

            ClubNotFoundResponseModel notFoundResponse =
                    clubsApi.getClubAfterDeletion(clubId, accessToken);

            String actualNotFoundDetail = notFoundResponse.detail();
            assertThat(actualNotFoundDetail).isEqualTo(expectedNotFoundDetail);
        });
    }

    @Test
    public void deleteNonExistingClubTest() {
        long nonExistingClubId = 999999999999999L;
        String expectedNotFoundDetail = "No Club matches the given query.";

            ClubNotFoundResponseModel notFoundResponse =
                    clubsApi.deleteNonExistingClub(nonExistingClubId, accessToken);

            String actualNotFoundDetail = notFoundResponse.detail();
            assertThat(actualNotFoundDetail).isEqualTo(expectedNotFoundDetail);
    }

    @Test
    public void deleteClubWithoutPermissionTest() {
        Faker faker = new Faker();
        username = faker.name().firstName() + System.currentTimeMillis();
        password = faker.name().firstName();

        step("New user registration", () -> {
            registrationApi.registration(new RegistrationBodyModel(username, password));
        });

        accessToken = step("Login by created user", () ->
                loginApi.loginAndGetAccessToken(new LoginBodyModel(username, password)));

        step("Club creating for delete", () -> {
            CreateClubBodyModel clubData = new CreateClubBodyModel(
                    faker.book().title() + " " + System.currentTimeMillis(),
                    faker.book().author(),
                    faker.number().numberBetween(1800, 2026),
                    faker.lorem().sentence(),
                    "https://t.me/test_chat_" + UUID.randomUUID().toString().substring(0, 8));

            ClubResponseModel clubResponse = clubsApi.createClub(clubData, accessToken);
            clubId = clubResponse.id();
        });

        String secondUsername = faker.name().firstName() + "_" + UUID.randomUUID().toString().substring(0, 8);
        String secondPassword = faker.name().firstName();
        String expectedForbiddenDetail = "You do not have permission to perform this action.";

        step("Second user registration", () -> {
            registrationApi.registration(new RegistrationBodyModel(secondUsername, secondPassword));
        });

        String secondAccessToken = step("Second user login", () ->
                loginApi.loginAndGetAccessToken(new LoginBodyModel(secondUsername, secondPassword)));

        step("Club deleting by another user", () -> {
            ClubAccessDeniedResponseModel accessDeniedResponse =
                    clubsApi.deleteClubWithoutPermission(clubId, secondAccessToken);

            String actualForbiddenDetail = accessDeniedResponse.detail();
            assertThat(actualForbiddenDetail).isEqualTo(expectedForbiddenDetail);
        });
    }
}

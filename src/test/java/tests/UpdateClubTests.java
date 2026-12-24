package tests;

import api.AuthApiClient;
import api.ClubsApiClient;
import api.RegistrationApiClient;
import models.clubs.ClubResponseModel;
import models.clubs.CreateClubBodyModel;
import models.clubs.InvalidTelegramChatLinkClubResponseModel;
import models.clubs.UpdateClubBodyModel;
import models.login.LoginBodyModel;
import models.registration.RegistrationBodyModel;
import net.datafaker.Faker;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;

public class UpdateClubTests extends TestBase {

    static String accessToken;
    static String username;
    static String password;
    static Integer clubId;
    static Integer clubOwner;
    static String clubCreated;

    String bookTitle;
    String bookAuthors;
    Integer publicationYear;
    String description;
    String telegramChatLink;

    private static final ClubsApiClient clubsApi = new ClubsApiClient();

    @BeforeAll
    public static void createUserAndClub() {
        Faker faker = new Faker();
        username = faker.name().firstName() + System.currentTimeMillis();
        password = faker.name().firstName();

        RegistrationApiClient registrationApi = new RegistrationApiClient();
        AuthApiClient loginApi = new AuthApiClient();

        RegistrationBodyModel registrationData = new RegistrationBodyModel(username, password);
            registrationApi.registration(registrationData);

            LoginBodyModel loginData = new LoginBodyModel(username, password);
            accessToken = loginApi.loginAndGetAccessToken(loginData);

            CreateClubBodyModel clubData = new CreateClubBodyModel(
                    faker.book().title() + " " + System.currentTimeMillis(),
                    faker.book().author(),
                    faker.number().numberBetween(1800, 2026),
                    faker.lorem().sentence(),
                    "https://t.me/test_chat_" + UUID.randomUUID().toString().substring(0, 8));

            ClubResponseModel clubResponse = clubsApi.createClub(clubData, accessToken);
            clubId = clubResponse.id();
            clubOwner = clubResponse.owner();
            clubCreated = clubResponse.created();
    }

    @BeforeEach
    public void prepareTestData() {
        Faker faker = new Faker();
        bookTitle = faker.book().title() + " " + System.currentTimeMillis();
        bookAuthors = faker.book().author();
        publicationYear = faker.number().numberBetween(1800, 2026);
        description = faker.lorem().sentence();
        telegramChatLink = "https://t.me/test_chat_" + UUID.randomUUID().toString().substring(0, 8);
    }

    @Test
    public void successfulUpdateClubTest() {
        step("Club updating", () -> {
            UpdateClubBodyModel updateData = new UpdateClubBodyModel(
                    bookTitle, bookAuthors, publicationYear, description, telegramChatLink);

            ClubResponseModel updateResponse = clubsApi.updateClub(updateData, clubId, accessToken);

            assertThat(updateResponse.id()).isEqualTo(clubId);
            assertThat(updateResponse.bookTitle()).isEqualTo(bookTitle);
            assertThat(updateResponse.bookAuthors()).isEqualTo(bookAuthors);
            assertThat(updateResponse.publicationYear()).isEqualTo(publicationYear);
            assertThat(updateResponse.description()).isEqualTo(description);
            assertThat(updateResponse.telegramChatLink()).isEqualTo(telegramChatLink);
            assertThat(updateResponse.owner()).isEqualTo(clubOwner);
            assertThat(updateResponse.members()).contains(clubOwner);
            assertThat(updateResponse.reviews()).isEmpty();
            assertThat(updateResponse.created()).isEqualTo(clubCreated);
            assertThat(updateResponse.modified()).isNotBlank();
        });
    }

    @Test
    public void invalidTelegramChatLinkUpdateClubTest() {
        String expectedTelegramChatLinkError = "Enter a valid URL.";
        String invalidTelegramChatLink = "telegram_link";

            UpdateClubBodyModel updateData = new UpdateClubBodyModel(
                    bookTitle, bookAuthors, publicationYear, description, invalidTelegramChatLink);

            InvalidTelegramChatLinkClubResponseModel invalidTelegramChatLinkResponse =
                    clubsApi.updateClubWithInvalidTelegramChatLink(updateData, clubId, accessToken);

            String actualTelegramChatLinkError =
                    invalidTelegramChatLinkResponse.telegramChatLink().getFirst();

            assertThat(actualTelegramChatLinkError).isEqualTo(expectedTelegramChatLinkError);
    }
}

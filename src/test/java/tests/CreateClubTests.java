package tests;

import api.AuthApiClient;
import api.ClubsApiClient;
import api.RegistrationApiClient;
import models.clubs.ClubResponseModel;
import models.clubs.CreateClubBodyModel;
import models.clubs.CreateClubWithoutBookTitleBodyModel;
import models.clubs.MissingBookTitleClubResponseModel;
import models.login.LoginBodyModel;
import models.registration.RegistrationBodyModel;
import net.datafaker.Faker;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;

public class CreateClubTests extends TestBase {

    static String accessToken;
    static String username;
    static String password;

    String bookTitle;
    String bookAuthors;
    Integer publicationYear;
    String description;
    String telegramChatLink;

    private final ClubsApiClient clubsApi = new ClubsApiClient();

    @BeforeAll
    public static void createUserAndGetAccessToken() {
        Faker faker = new Faker();
        username = faker.name().firstName() + System.currentTimeMillis();
        password = faker.name().firstName();

        RegistrationApiClient registrationApi = new RegistrationApiClient();
        AuthApiClient loginApi = new AuthApiClient();

        RegistrationBodyModel registrationData = new RegistrationBodyModel(username, password);
        registrationApi.registration(registrationData);

        LoginBodyModel loginData = new LoginBodyModel(username, password);
        accessToken = loginApi.loginAndGetAccessToken(loginData);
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
    public void successfulCreateClubTest() {
            CreateClubBodyModel clubData = new CreateClubBodyModel(
                    bookTitle, bookAuthors, publicationYear, description, telegramChatLink);

            ClubResponseModel clubResponse = clubsApi.createClub(clubData, accessToken);

            assertThat(clubResponse.id()).isGreaterThan(0);
            assertThat(clubResponse.bookTitle()).isEqualTo(bookTitle);
            assertThat(clubResponse.bookAuthors()).isEqualTo(bookAuthors);
            assertThat(clubResponse.publicationYear()).isEqualTo(publicationYear);
            assertThat(clubResponse.description()).isEqualTo(description);
            assertThat(clubResponse.telegramChatLink()).isEqualTo(telegramChatLink);
            assertThat(clubResponse.owner()).isGreaterThan(0);
            assertThat(clubResponse.members()).containsExactly(clubResponse.owner());
            assertThat(clubResponse.reviews()).isEmpty();
            assertThat(clubResponse.created()).isNotBlank();
            assertThat(clubResponse.modified()).isNull();
    }

    @Test
    public void missingBookTitleCreateClubTest() {
        String expectedBookTitleError = "This field is required.";

            CreateClubWithoutBookTitleBodyModel clubData = new CreateClubWithoutBookTitleBodyModel(
                    bookAuthors, publicationYear, description, telegramChatLink);

            MissingBookTitleClubResponseModel missingBookTitleResponse =
                    clubsApi.createClubWithMissingBookTitle(clubData, accessToken);

            String actualBookTitleError = missingBookTitleResponse.bookTitle().getFirst();
            assertThat(actualBookTitleError).isEqualTo(expectedBookTitleError);
    }
}

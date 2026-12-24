package tests;

import api.AuthApiClient;
import api.RegistrationApiClient;
import api.UpdateApiClient;
import models.login.LoginBodyModel;
import models.registration.RegistrationBodyModel;
import models.update.MissingUsernameUpdateRequestBodyModel;
import models.update.MissingUsernameUpdateResponseBodyModel;
import models.update.SuccessfulUpdateResponseBodyModel;
import models.update.UpdateRequestBodyModel;
import net.datafaker.Faker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static io.qameta.allure.Allure.step;
import static io.restassured.RestAssured.given;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

public class UpdateTests extends TestBase {

    static String accessToken;
    String username;
    String password;
    String usernameNew;
    String firstName;
    String lastName;
    String email;

    private final AuthApiClient loginApi = new AuthApiClient();
    private final RegistrationApiClient registrationApi = new RegistrationApiClient ();
    private final UpdateApiClient updateApi = new UpdateApiClient ();


    @BeforeEach
    public void prepareTestData() {
        Faker faker = new Faker();
        username = faker.name().firstName() + System.currentTimeMillis();
        password = faker.name().firstName();
        usernameNew = faker.name().firstName() + "_" + UUID.randomUUID().toString().substring(0, 8);;
        firstName = faker.name().firstName();
        lastName = faker.name().lastName();
        email = faker.internet().emailAddress();
    }

    @Test
    public void successfulUpdateTest() {

        RegistrationBodyModel registrationData = new  RegistrationBodyModel(username, password);

        step("New user registration", () -> {
                registrationApi.registration(registrationData);
        });

        step("Login by created user", () -> {
        LoginBodyModel loginData = new LoginBodyModel(username, password);

        accessToken = loginApi.loginAndGeatAccessToken(loginData);
        });

        step("Update request", () -> {
        UpdateRequestBodyModel updateData =
                new  UpdateRequestBodyModel(usernameNew, firstName, lastName, email);
        String ipAddrRegexp = "^((25[0-5]|2[0-4]\\d|1\\d\\d|[1-9]?\\d)\\.)" +
                "{3}(25[0-5]|2[0-4]\\d|1\\d\\d|[1-9]?\\d)$";

        SuccessfulUpdateResponseBodyModel updateResponse =
                updateApi.update(updateData, accessToken);

        Integer actualId = updateResponse.id();
        String actualUsername = updateResponse.username();
        String actualFirstName = updateResponse.firstName();
        String actualLastName = updateResponse.lastName();
        String actualEmail = updateResponse.email();
        String actualRemoteAddr = updateResponse.remoteAddr();
        assertThat(actualId).isGreaterThan(0);
        assertThat(actualUsername).isEqualTo(usernameNew);
        assertThat(actualFirstName).isEqualTo(firstName);
        assertThat(actualLastName).isEqualTo(lastName);
        assertThat(actualEmail).isEqualTo(email);
        assertThat(actualRemoteAddr).matches(ipAddrRegexp);
        });
    }

    @Test
    public void missingUserUpdateTest() {

        RegistrationBodyModel registrationData = new  RegistrationBodyModel(username, password);

        step("New user registration", () -> {
            registrationApi.registration(registrationData);
        });

        step("Login by created user", () -> {
            LoginBodyModel loginData = new LoginBodyModel(username, password);

            accessToken = loginApi.loginAndGeatAccessToken(loginData);
        });

        step("Update request with missing username in request body", () -> {
        MissingUsernameUpdateRequestBodyModel updateData =
                new  MissingUsernameUpdateRequestBodyModel(firstName, lastName, email);
        String expectedUsernameError = "This field is required.";

        MissingUsernameUpdateResponseBodyModel missingUsernameUpdateResponse =
                updateApi.updateWithMissingUsername(updateData, accessToken);

        String actualUsernameError = missingUsernameUpdateResponse.username().getFirst();
        assertThat(actualUsernameError).isEqualTo(expectedUsernameError);

        });
    }

}

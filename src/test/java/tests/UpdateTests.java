package tests;

import models.login.LoginBodyModel;
import models.registration.RegistrationBodyModel;
import models.registration.RegistrationResponseModel;
import models.update.MissingUsernameUpdateRequestBodyModel;
import models.update.MissingUsernameUpdateResponseBodyModel;
import models.update.SuccessfulUpdateResponseBodeModel;
import models.update.UpdateRequestBodyModel;
import net.datafaker.Faker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static io.qameta.allure.Allure.step;
import static io.restassured.RestAssured.given;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static specs.login.LoginSpec.loginRequestSpec;
import static specs.login.LoginSpec.successfulLoginResponseSpec;
import static specs.registration.RegistrationSpec.registrationRequestSpec;
import static specs.registration.RegistrationSpec.successfulRegistrationResponseSpec;
import static specs.update.UpdateSpec.*;

public class UpdateTests extends TestBase {

    static String accessToken;
    String username;
    String password;
    String usernameNew;
    String firstName;
    String lastName;
    String email;

    @BeforeEach
    public void prepareTestData() {
        Faker faker = new Faker();
        username = faker.name().firstName();
        password = faker.name().firstName();
        usernameNew = faker.name().firstName();
        firstName = faker.name().firstName();
        lastName = faker.name().lastName();
        email = faker.internet().emailAddress();
    }

    @Test
    public void successfulUpdateTest() {

        RegistrationBodyModel registrationData = new  RegistrationBodyModel(username, password);

        step("New user registration", () -> {
                given(registrationRequestSpec)
                .body(registrationData)
                .when()
                .post("/users/register/")
                .then()
                .spec(successfulRegistrationResponseSpec)
                .extract()
                .as(RegistrationResponseModel.class);
        });

        step("Login by created user", () -> {
        LoginBodyModel loginData = new LoginBodyModel(username, password);

        accessToken = given(loginRequestSpec)
                .body(loginData)
                .when()
                .post("/auth/token/")
                .then()
                .spec(successfulLoginResponseSpec)
                .extract().body().path("access");
        });

        step("Update request", () -> {
        UpdateRequestBodyModel updateData =
                new  UpdateRequestBodyModel(usernameNew, firstName, lastName, email);
        String ipAddrRegexp = "^((25[0-5]|2[0-4]\\d|1\\d\\d|[1-9]?\\d)\\.)" +
                "{3}(25[0-5]|2[0-4]\\d|1\\d\\d|[1-9]?\\d)$";

        SuccessfulUpdateResponseBodeModel updateResponse =
                given(updateRequestSpec)
                        .header("Authorization", "Bearer " + accessToken)
                        .body(updateData)
                        .when()
                        .put("/users/me/")
                        .then()
                        .spec(successfulUpdateResponseSpec)
                        .extract()
                        .as(SuccessfulUpdateResponseBodeModel.class);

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

        step("New user registration", () -> {
        RegistrationBodyModel registrationData = new  RegistrationBodyModel(username, password);

        given(registrationRequestSpec)
                .body(registrationData)
                .when()
                .post("/users/register/")
                .then()
                .spec(successfulRegistrationResponseSpec)
                .extract()
                .as(RegistrationResponseModel.class);
        });

        step("Login by created user", () -> {
        LoginBodyModel loginData = new LoginBodyModel(username, password);

        accessToken = given(loginRequestSpec)
                .body(loginData)
                .when()
                .post("/auth/token/")
                .then()
                .spec(successfulLoginResponseSpec)
                .extract().body().path("access");
        });

        step("Update request with missing username in request body", () -> {
        MissingUsernameUpdateRequestBodyModel updateData =
                new  MissingUsernameUpdateRequestBodyModel(firstName, lastName, email);
        String expectedUsernameError = "This field is required.";

        MissingUsernameUpdateResponseBodyModel missingUsernameUpdateResponse =
                given(updateRequestSpec)
                        .header("Authorization", "Bearer " + accessToken)
                        .body(updateData)
                        .when()
                        .put("/users/me/")
                        .then()
                        .spec(missingUserUpdateResponseSpec)
                        .extract()
                        .as(MissingUsernameUpdateResponseBodyModel.class);

        String actualUsernameError = missingUsernameUpdateResponse.username().getFirst();

        assertThat(actualUsernameError).isEqualTo(expectedUsernameError);

        });
    }

}

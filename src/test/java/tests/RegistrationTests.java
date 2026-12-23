package tests;

import models.registration.ExistingUserRegistrationResponseModel;
import models.registration.RegistrationBodyModel;
import models.registration.RegistrationResponseModel;
import net.datafaker.Faker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static io.qameta.allure.Allure.step;
import static io.restassured.RestAssured.given;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.hamcrest.Matchers.notNullValue;
import static specs.registration.RegistrationSpec.registrationRequestSpec;
import static specs.registration.RegistrationSpec.successfulRegistrationResponseSpec;

public class RegistrationTests extends TestBase {

    String username;
    String password;

    @BeforeEach
    public void prepareTestData() {
        Faker faker = new Faker();
        username = faker.name().firstName();
        password = faker.name().firstName();
    }

    @Test
    public void successfulRegistrationTest_with_records() {

        RegistrationBodyModel registrationData = new  RegistrationBodyModel(username, password);
        String ipAddrRegexp = "^((25[0-5]|2[0-4]\\d|1\\d\\d|[1-9]?\\d)\\.)" +
                "{3}(25[0-5]|2[0-4]\\d|1\\d\\d|[1-9]?\\d)$";

        RegistrationResponseModel registrationResponse = given(registrationRequestSpec)
                .body(registrationData)
                .when()
                .post("/users/register/")
                .then()
                .spec(successfulRegistrationResponseSpec)
                .extract()
                .as(RegistrationResponseModel.class);

        Integer actualId = registrationResponse.id();
        String actualUsername = registrationResponse.username();
        String actualFirstName = registrationResponse.firstName();
        String actualLastName = registrationResponse.lastName();
        String actualEmail = registrationResponse.email();
        String actualRemoteAddr = registrationResponse.remoteAddr();

        assertThat(actualId).isGreaterThan(0);
        assertThat(actualUsername).isEqualTo(username);
        assertThat(actualFirstName).isEmpty();
        assertThat(actualLastName).isEmpty();
        assertThat(actualEmail).isEmpty();
        assertThat(actualRemoteAddr).matches(ipAddrRegexp);

    }

    @Test
    public void existingUserTest() {

        RegistrationBodyModel registrationData = new  RegistrationBodyModel(username, password);
        String expectedError = "A user with that username already exists.";

        step("New user registration", () -> {
        RegistrationResponseModel registrationResponse =
                given(registrationRequestSpec)
                .body(registrationData)
                .when()
                .post("/users/register/")
                .then()
                .spec(successfulRegistrationResponseSpec)
                .extract()
                .as(RegistrationResponseModel.class);

        String actualUsername = registrationResponse.username();

        assertThat(actualUsername).isEqualTo(username);
        });

        step("Registration with an already registered username", () -> {
        ExistingUserRegistrationResponseModel existingUserResponse =
                given(registrationRequestSpec)
                .body(registrationData)
                .when()
                .post("/users/register/")
                .then()
                .log().all()
                .extract().body()
                .as(ExistingUserRegistrationResponseModel.class);

        String actualError = existingUserResponse.username().getFirst();

        assertThat(actualError).isEqualTo(expectedError);
        });

    }
}

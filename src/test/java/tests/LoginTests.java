package tests;

import models.login.*;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;
import static specs.login.LoginSpec.*;

public class LoginTests extends TestBase {

    String username = "qaguru";
    String password = "qaguru123";
    String wrongPassword = "123";
    String nonExistingUser = "NnOoNnEeXiSsTtIiNnGg";

    @Test
    public void successfulLoginTest(){

        LoginBodyModel loginData = new LoginBodyModel(username, password);
        String expectedTokenPath = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9";

        LoginResponseModel loginResponse = given(loginRequestSpec)
                .body(loginData)
                .when()
                .post("/auth/token/")
                .then()
                .spec(successfulLoginResponseSpec)
                .extract().body().as(LoginResponseModel.class);


        String actualAccess = loginResponse.access();
        String actualRefresh = loginResponse.refresh();

        assertThat(actualAccess).startsWith(expectedTokenPath);
        assertThat(actualRefresh).startsWith(expectedTokenPath);
        assertThat(actualAccess).isNotEqualTo(actualRefresh);
    }

    @Test
    public void wrongPasswordLoginTest(){

        LoginBodyModel loginData = new LoginBodyModel(username, wrongPassword);
        String expectedDetailError = "Invalid username or password.";


        WrongCredentialsLoginResponseModel loginResponse = given(loginRequestSpec)
                .body(loginData)
                .when()
                .post("/auth/token/")
                .then()
                .spec(wrongCredentialsResponseSpec)
                .extract().body().as(WrongCredentialsLoginResponseModel.class);


        String actualDetailError = loginResponse.detail();

        assertThat(actualDetailError).isEqualTo(expectedDetailError);
    }

    @Test
    public void nonExistingUserLoginTest(){

        LoginBodyModel loginData = new LoginBodyModel(nonExistingUser, wrongPassword);
        String expectedDetailError = "Invalid username or password.";


        WrongCredentialsLoginResponseModel loginResponse = given(loginRequestSpec)
                .body(loginData)
                .when()
                .post("/auth/token/")
                .then()
                .spec(wrongCredentialsResponseSpec)
                .extract().body().as(WrongCredentialsLoginResponseModel.class);


        String actualDetailError = loginResponse.detail();

        assertThat(actualDetailError).isEqualTo(expectedDetailError);
    }

    @Test
    public void missingUserLoginTest(){

        LoginBodyModel loginData = new LoginBodyModel(null, wrongPassword);
        String expectedUsernameError = "This field may not be null.";


        MissingUsernameLoginResponseModel missingUsernameResponse = given(loginRequestSpec)
                .body(loginData)
                .when()
                .post("/auth/token/")
                .then()
                .spec(missingUserRegistrationResponseSpec)
                .extract().body().as(MissingUsernameLoginResponseModel.class);


        String actualUsernameError = missingUsernameResponse.username().getFirst();

        assertThat(actualUsernameError).isEqualTo(expectedUsernameError);
    }

    @Test
    public void missingPasswordLoginTest(){

        LoginWithoutPasswordBodyModel loginData = new LoginWithoutPasswordBodyModel(username);
        String expectedPasswordError = "This field is required.";


        MissingPasswordLoginResponseModel missingPasswordResponse = given(loginRequestSpec)
                .body(loginData)
                .when()
                .post("/auth/token/")
                .then()
                .spec(missingPasswordRegistrationResponseSpec)
                .extract().body().as(MissingPasswordLoginResponseModel.class);


        String actualPasswordError = missingPasswordResponse.password().getFirst();

        assertThat(actualPasswordError).isEqualTo(expectedPasswordError);
    }

}

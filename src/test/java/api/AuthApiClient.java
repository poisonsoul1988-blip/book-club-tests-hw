package api;

import models.login.*;
import models.logout.EmptyTokenLogoutResponseBodyModel;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static specs.login.LoginSpec.*;
import static specs.logout.LogoutSpec.*;

public class AuthApiClient {

    public LoginResponseModel login (LoginBodyModel loginData) {
        return given(loginRequestSpec)
                .body(loginData)
                .when()
                .post("/auth/token/")
                .then()
                .spec(successfulLoginResponseSpec)
                .extract().body().as(LoginResponseModel.class);
    }
    public String loginAndGetAuthToken (LoginBodyModel loginData) {
        return given(loginRequestSpec)
                .body(loginData)
                .when()
                .post("/auth/token/")
                .then()
                .spec(successfulLoginResponseSpec)
                .extract().body().path("refresh");
    }

    public String loginAndGeatAccessToken (LoginBodyModel loginData) {
        return given(loginRequestSpec)
                .body(loginData)
                .when()
                .post("/auth/token/")
                .then()
                .spec(successfulLoginResponseSpec)
                .extract().body().path("access");
    }

    public WrongCredentialsLoginResponseModel loginWithWrongCredentials(LoginBodyModel loginData) {
        return given(loginRequestSpec)
                .body(loginData)
                .when()
                .post("/auth/token/")
                .then()
                .spec(wrongCredentialsResponseSpec)
                .extract().body().as(WrongCredentialsLoginResponseModel.class);
    }

    public MissingUsernameLoginResponseModel loginWithMissingUsername(LoginBodyModel loginData) {
        return given(loginRequestSpec)
                .body(loginData)
                .when()
                .post("/auth/token/")
                .then()
                .spec(missingUserRegistrationResponseSpec)
                .extract().body().as(MissingUsernameLoginResponseModel.class);
    }

    public MissingPasswordLoginResponseModel loginWithMissingPassword(LoginWithoutPasswordBodyModel loginData) {
        return given(loginRequestSpec)
                .body(loginData)
                .when()
                .post("/auth/token/")
                .then()
                .spec(missingPasswordRegistrationResponseSpec)
                .extract().body().as(MissingPasswordLoginResponseModel.class);
    }

    public void logout(String logoutData) {
        given(logoutRequestSpec)
                .body(logoutData)
                .when()
                .post("/auth/logout/")
                .then()
                .spec(successfulLogoutResponseSpec)
                .body(equalTo("{}"));
    }

    public EmptyTokenLogoutResponseBodyModel logoutWithMissingToken(String logoutData) {
        return given(logoutRequestSpec)
                .body(logoutData)
                .when()
                .post("/auth/logout/")
                .then()
                .spec(emptyTokenResponseSpec)
                .extract()
                .as(EmptyTokenLogoutResponseBodyModel.class);
    }
}

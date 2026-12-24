package tests;

import api.AuthApiClient;
import models.login.LoginBodyModel;
import models.logout.EmptyTokenLogoutResponseBodyModel;
import models.update.MissingUsernameUpdateResponseBodyModel;
import org.junit.jupiter.api.Test;

import static io.qameta.allure.Allure.step;
import static io.restassured.RestAssured.given;
import static java.lang.String.format;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.hamcrest.Matchers.emptyString;
import static org.hamcrest.Matchers.equalTo;
import static specs.login.LoginSpec.loginRequestSpec;
import static specs.login.LoginSpec.successfulLoginResponseSpec;
import static specs.logout.LogoutSpec.*;

public class LogoutTests extends TestBase {

    String username = "qaguru";
    String password = "qaguru123";

    private final AuthApiClient api = new AuthApiClient();

    @Test
    public void successfulLogoutTest(){
        LoginBodyModel loginData = new LoginBodyModel(username, password);

        String refreshToken = step("Authorization and getting a token", () ->
            api.loginAndGetAuthToken(loginData));

        step("Logout request", () -> {
            String logoutData = format("{\"refresh\": \"%s\"}", refreshToken);
            api.logout(logoutData);
        });
    }

    @Test
    public void missingTokenLogoutTest(){
        String logoutData = "";
        String expectedTokenError = "This field is required.";

        EmptyTokenLogoutResponseBodyModel emptyTokenLogoutResponse =
                api.logoutWithMissingToken(logoutData);

        String actualUsernameError = emptyTokenLogoutResponse.refresh().getFirst();
        assertThat(actualUsernameError).isEqualTo(expectedTokenError);
    }
}

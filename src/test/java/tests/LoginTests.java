package tests;

import api.AuthApiClient;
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

    private final AuthApiClient api = new AuthApiClient();

    @Test
    public void successfulLoginTest(){

        LoginBodyModel loginData = new LoginBodyModel(username, password);
        String expectedTokenPath = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9";
        LoginResponseModel loginResponse = api.login(loginData);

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

        WrongCredentialsLoginResponseModel loginResponse = api.loginWithWrongCredentials(loginData);

        String actualDetailError = loginResponse.detail();
        assertThat(actualDetailError).isEqualTo(expectedDetailError);
    }

    @Test
    public void nonExistingUserLoginTest(){

        LoginBodyModel loginData = new LoginBodyModel(nonExistingUser, wrongPassword);
        String expectedDetailError = "Invalid username or password.";

        WrongCredentialsLoginResponseModel loginResponse = api.loginWithWrongCredentials(loginData);

        String actualDetailError = loginResponse.detail();
        assertThat(actualDetailError).isEqualTo(expectedDetailError);
    }

    @Test
    public void missingUserLoginTest(){

        LoginBodyModel loginData = new LoginBodyModel(null, wrongPassword);
        String expectedUsernameError = "This field may not be null.";

        MissingUsernameLoginResponseModel missingUsernameResponse = api.loginWithMissingUsername(loginData);

        String actualUsernameError = missingUsernameResponse.username().getFirst();
        assertThat(actualUsernameError).isEqualTo(expectedUsernameError);
    }

    @Test
    public void missingPasswordLoginTest(){

        LoginWithoutPasswordBodyModel loginData = new LoginWithoutPasswordBodyModel(username);
        String expectedPasswordError = "This field is required.";

        MissingPasswordLoginResponseModel missingPasswordResponse = api.loginWithMissingPassword(loginData);

        String actualPasswordError = missingPasswordResponse.password().getFirst();
        assertThat(actualPasswordError).isEqualTo(expectedPasswordError);
    }

}

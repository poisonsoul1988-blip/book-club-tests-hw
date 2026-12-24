package api;

import models.registration.ExistingUserRegistrationResponseModel;
import models.registration.RegistrationBodyModel;
import models.registration.RegistrationResponseModel;

import static io.restassured.RestAssured.given;
import static specs.registration.RegistrationSpec.registrationRequestSpec;
import static specs.registration.RegistrationSpec.successfulRegistrationResponseSpec;

public class RegistrationApiClient {

    public RegistrationResponseModel registration (RegistrationBodyModel registrationData) {
        return given(registrationRequestSpec)
                .body(registrationData)
                .when()
                .post("/users/register/")
                .then()
                .spec(successfulRegistrationResponseSpec)
                .extract()
                .as(RegistrationResponseModel.class);
    }

    public ExistingUserRegistrationResponseModel registrationWithExistingUsername
            (RegistrationBodyModel  registrationData) {
        return given(registrationRequestSpec)
                .body(registrationData)
                .when()
                .post("/users/register/")
                .then()
                .log().all()
                .extract().body()
                .as(ExistingUserRegistrationResponseModel.class);
    }
}

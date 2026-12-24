package api;

import models.update.MissingUsernameUpdateRequestBodyModel;
import models.update.MissingUsernameUpdateResponseBodyModel;
import models.update.SuccessfulUpdateResponseBodyModel;
import models.update.UpdateRequestBodyModel;

import static io.restassured.RestAssured.given;
import static specs.update.UpdateSpec.*;

public class UpdateApiClient {

    public SuccessfulUpdateResponseBodyModel update(
            UpdateRequestBodyModel updateData, String accessToken) {
        return given(updateRequestSpec)
                .header("Authorization", "Bearer " + accessToken)
                .body(updateData)
                .when()
                .put("/users/me/")
                .then()
                .spec(successfulUpdateResponseSpec)
                .extract()
                .as(SuccessfulUpdateResponseBodyModel.class);
    }

    public MissingUsernameUpdateResponseBodyModel updateWithMissingUsername(
            MissingUsernameUpdateRequestBodyModel updateData, String accessToken) {
        return given(updateRequestSpec)
                .header("Authorization", "Bearer " + accessToken)
                .body(updateData)
                .when()
                .put("/users/me/")
                .then()
                .spec(missingUserUpdateResponseSpec)
                .extract()
                .as(MissingUsernameUpdateResponseBodyModel.class);
    }
}

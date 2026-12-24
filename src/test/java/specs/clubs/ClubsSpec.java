package specs.clubs;

import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;

import static allure.CustomAllureListener.withCustomTemplate;
import static io.restassured.RestAssured.with;
import static io.restassured.filter.log.LogDetail.ALL;
import static io.restassured.http.ContentType.JSON;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.notNullValue;

public class ClubsSpec {

    public static RequestSpecification clubsRequestSpec = with()
            .filter(withCustomTemplate())
            .log().all()
            .accept(JSON)
            .contentType(JSON)
            .basePath("/api/v1");

    public static ResponseSpecification successfulClubsResponseSpec = new ResponseSpecBuilder()
            .log(ALL)
            .expectStatusCode(200)
            .expectBody(matchesJsonSchemaInClasspath
                    ("schemas/clubs/get_clubs_response_schema.json"))
            .expectBody("count", notNullValue())
            .expectBody("results", notNullValue())
            .build();

    public static ResponseSpecification successfulCreateClubResponseSpec = new ResponseSpecBuilder()
            .log(ALL)
            .expectStatusCode(201)
            .expectBody(matchesJsonSchemaInClasspath
                    ("schemas/clubs/create_club_response_schema.json"))
            .expectBody("id", notNullValue())
            .expectBody("owner", notNullValue())
            .build();

    public static ResponseSpecification missingBookTitleCreateClubResponseSpec = new ResponseSpecBuilder()
            .log(ALL)
            .expectStatusCode(400)
            .expectBody(matchesJsonSchemaInClasspath
                    ("schemas/clubs/create_club_missing_book_title_response_schema.json"))
            .expectBody("bookTitle", notNullValue())
            .build();

    public static ResponseSpecification successfulUpdateClubResponseSpec = new ResponseSpecBuilder()
            .log(ALL)
            .expectStatusCode(200)
            .expectBody(matchesJsonSchemaInClasspath
                    ("schemas/clubs/update_club_response_schema.json"))
            .expectBody("id", notNullValue())
            .expectBody("owner", notNullValue())
            .build();

    public static ResponseSpecification invalidTelegramChatLinkUpdateClubResponseSpec = new ResponseSpecBuilder()
            .log(ALL)
            .expectStatusCode(400)
            .expectBody(matchesJsonSchemaInClasspath
                    ("schemas/clubs/update_club_invalid_telegram_chat_link_response_schema.json"))
            .expectBody("telegramChatLink", notNullValue())
            .build();

    public static ResponseSpecification successfulDeleteClubResponseSpec = new ResponseSpecBuilder()
            .log(ALL)
            .expectStatusCode(204)
            .build();

    public static ResponseSpecification getClubNotFoundResponseSpec = new ResponseSpecBuilder()
            .log(ALL)
            .expectStatusCode(404)
            .expectBody(matchesJsonSchemaInClasspath
                    ("schemas/clubs/get_club_not_found_response_schema.json"))
            .expectBody("detail", notNullValue())
            .build();

    public static ResponseSpecification deleteClubNotFoundResponseSpec = new ResponseSpecBuilder()
            .log(ALL)
            .expectStatusCode(404)
            .expectBody(matchesJsonSchemaInClasspath
                    ("schemas/clubs/delete_club_not_found_response_schema.json"))
            .expectBody("detail", notNullValue())
            .build();

    public static ResponseSpecification deleteClubForbiddenResponseSpec = new ResponseSpecBuilder()
            .log(ALL)
            .expectStatusCode(403)
            .expectBody(matchesJsonSchemaInClasspath
                    ("schemas/clubs/delete_club_forbidden_response_schema.json"))
            .expectBody("detail", notNullValue())
            .build();
}

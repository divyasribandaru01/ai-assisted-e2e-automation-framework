package com.aiqa.api;

import com.aiqa.config.ConfigReader;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.emptyOrNullString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.not;

/**
 * Restful Booker: token authentication and a full booking lifecycle.
 * Each test creates its own data, so tests can run in any order and be retried safely.
 */
public class BookingApiTest extends ApiBaseTest {

    private RequestSpecification bookingSpec;

    @BeforeClass
    public void setUpBookingApi() {
        bookingSpec = new RequestSpecBuilder()
                .setBaseUri(ConfigReader.get("booking.baseUrl"))
                .setContentType(ContentType.JSON)
                //This API returns 418 unless Accept is exactly application/json
                .addHeader("Accept", "application/json")
                .log(LogDetail.METHOD)
                .log(LogDetail.URI)
                .build();
    }

    @Test(groups = {"api", "smoke"}, description = "Create, read, update and delete a booking")
    public void bookingLifecycle() {
        String token = createToken();
        int bookingId = createBooking("Asha", 1500);

        // Read
        given().spec(bookingSpec)
        .when().get("/booking/" + bookingId)
        .then()
                .statusCode(200)
                .body("firstname", equalTo("Asha"))
                .body("totalprice", equalTo(1500));

        // Update (needs the token)
        given().spec(bookingSpec)
                .cookie("token", token)
                .body(bookingBody("Meera", 2000))
        .when().put("/booking/" + bookingId)
        .then()
                .statusCode(200);

        // Read again, to prove the update was saved
        given().spec(bookingSpec)
        .when().get("/booking/" + bookingId)
        .then()
                .statusCode(200)
                .body("firstname", equalTo("Meera"))
                .body("totalprice", equalTo(2000));

        // Delete: this API returns 201, not the usual 200 or 204
        given().spec(bookingSpec)
                .cookie("token", token)
        .when().delete("/booking/" + bookingId)
        .then()
                .statusCode(201);

        // It is really gone
        given().spec(bookingSpec)
        .when().get("/booking/" + bookingId)
        .then()
                .statusCode(404);
    }

    @Test(groups = {"api", "negative"}, description = "Update without a token is rejected")
    public void updateWithoutTokenIsForbidden() {
        int bookingId = createBooking("Asha", 1500);

        given().spec(bookingSpec)
                .body(bookingBody("Meera", 2000))
        .when().put("/booking/" + bookingId)
        .then()
                .statusCode(403);
    }

    @Test(groups = {"api", "negative"}, description = "Wrong password does not return a token")
    public void wrongPasswordGetsNoToken() {
        // This API answers 200 even for a failed login, so the body has to be checked
        given().spec(bookingSpec)
                .body(Map.of("username", ConfigReader.get("booking.username"), "password", "wrong"))
        .when().post("/auth")
        .then()
                .statusCode(200)
                .body("token", emptyOrNullString())
                .body("reason", equalTo("Bad credentials"));
    }

    private String createToken() {
        return given().spec(bookingSpec)
                .body(Map.of(
                        "username", ConfigReader.get("booking.username"),
                        "password", ConfigReader.get("booking.password")))
        .when().post("/auth")
        .then()
                .statusCode(200)
                .body("token", not(emptyOrNullString()))
                .extract().path("token");
    }

    private int createBooking(String firstName, int price) {
        return given().spec(bookingSpec)
                .body(bookingBody(firstName, price))
        .when().post("/booking")
        .then()
                .statusCode(200)
                .body("booking.firstname", equalTo(firstName))
                .extract().path("bookingid");
    }

    private Map<String, Object> bookingBody(String firstName, int price) {
        return Map.of(
                "firstname", firstName,
                "lastname", "Tester",
                "totalprice", price,
                "depositpaid", true,
                "bookingdates", Map.of("checkin", "2027-01-10", "checkout", "2027-01-12"),
                "additionalneeds", "Breakfast");
    }
}

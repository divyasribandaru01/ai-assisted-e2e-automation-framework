package com.aiqa.api;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * Data-driven API tests. [Copilot] DataProvider rows suggested by Copilot inline
 * completion after writing the first row by hand.
 */
public class UsersApiTest extends ApiBaseTest {

    @DataProvider(name = "users")
    public Object[][] users() {
        return new Object[][]{
                {1, "Leanne Graham", "Bret"},
                {2, "Ervin Howell", "Antonette"},
                {3, "Clementine Bauch", "Samantha"}
        };
    }

    @Test(dataProvider = "users", groups = {"api"}, description = "GET user by id returns correct data")
    public void getUserById(int id, String name, String username) {
        given().spec(spec)
        .when().get("/users/" + id)
        .then()
                .statusCode(200)
                .body("name", equalTo(name))
                .body("username", equalTo(username))
                .body("email", containsString("@"));
    }

    @Test(groups = {"api"}, description = "Query param filters posts by user")
    public void filterPostsByUser() {
        given().spec(spec)
                .queryParam("userId", 1)
        .when().get("/posts")
        .then()
                .statusCode(200)
                .body("size()", equalTo(10))
                .body("userId", everyItem(equalTo(1)));
    }
}

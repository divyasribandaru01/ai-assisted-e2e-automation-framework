package com.aiqa.api;

import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.*;

/**
 * CRUD tests for https://jsonplaceholder.typicode.com/posts
 *
 * [Copilot] Generated with .github/prompts/generate-api-test.prompt.md.
 * Reviewed: Copilot asserted that a created post can then be fetched with GET; that is
 * false for this fake API (writes are not persisted), so that check was removed and
 * documented in AI_USAGE.md as a "hallucination caught in review".
 */
public class PostsApiTest extends ApiBaseTest {

    @Test(groups = {"api", "smoke"}, description = "GET all posts returns 100 posts")
    public void getAllPosts() {
        given().spec(spec)
        .when().get("/posts")
        .then()
                .statusCode(200)
                .time(lessThan(5000L))
                .body("size()", equalTo(100))
                .body("[0].id", notNullValue());
    }

    @Test(groups = {"api"}, description = "GET single post matches JSON schema")
    public void getSinglePostMatchesSchema() {
        given().spec(spec)
        .when().get("/posts/1")
        .then()
                .statusCode(200)
                .body("id", equalTo(1))
                .body(matchesJsonSchemaInClasspath("schemas/post-schema.json"));
    }

    @Test(groups = {"api", "smoke"}, description = "POST creates a post")
    public void createPost() {
        Post request = new Post(1, "AI-assisted testing", "Written with GitHub Copilot");

        Post created = given().spec(spec)
                .body(request)
        .when().post("/posts")
        .then()
                .statusCode(201)
                .extract().as(Post.class);

        Assert.assertNotNull(created.getId(), "id should be generated");
        Assert.assertEquals(created.getTitle(), request.getTitle());
        Assert.assertEquals(created.getBody(), request.getBody());
    }

    @Test(groups = {"api"}, description = "PUT updates a post")
    public void updatePost() {
        Post update = new Post(1, "Updated title", "Updated body");

        given().spec(spec)
                .body(update)
        .when().put("/posts/1")
        .then()
                .statusCode(200)
                .body("title", equalTo("Updated title"));
    }

    @Test(groups = {"api"}, description = "DELETE returns 200")
    public void deletePost() {
        Response res = given().spec(spec).when().delete("/posts/1");
        Assert.assertEquals(res.statusCode(), 200);
    }

    @Test(groups = {"api", "negative"}, description = "GET unknown post returns 404")
    public void getUnknownPostReturns404() {
        given().spec(spec)
        .when().get("/posts/99999")
        .then()
                .statusCode(404);
    }
}

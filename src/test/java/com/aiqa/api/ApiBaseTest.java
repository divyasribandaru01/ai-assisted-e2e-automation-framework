package com.aiqa.api;

import com.aiqa.config.ConfigReader;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.testng.annotations.BeforeClass;

public abstract class ApiBaseTest {

    protected RequestSpecification spec;

    @BeforeClass
    public void setUpApi() {
        spec = new RequestSpecBuilder()
                .setBaseUri(ConfigReader.get("api.baseUrl"))
                .setContentType(ContentType.JSON)
                .log(LogDetail.METHOD)
                .log(LogDetail.URI)
                .build();
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }
}

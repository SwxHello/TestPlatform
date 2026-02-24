package com.wxshen.test.base;

import io.restassured.RestAssured;
import io.restassured.specification.RequestSpecification;
import org.testng.annotations.BeforeClass;

public class BaseApiTest {
    protected RequestSpecification requestSpec;

    @BeforeClass
    public void setUp() {
        RestAssured.baseURI = "http://localhost";
        RestAssured.port = 28019;
        RestAssured.basePath = "/api/v1";

        requestSpec = RestAssured.given()
                .contentType("application/json")
                .log().all();
    }
}

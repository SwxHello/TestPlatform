package com.wxshen.test.api;

import com.wxshen.test.base.BaseApiTest;
import org.testng.annotations.Test;

import java.util.List;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class CategoryApiTest extends BaseApiTest {
    @Test(description = "测试获取分类列表")
    public void testGetCategoriesSuccess(){
        given()
                .spec(requestSpec)
                .when()
                .get("/categories")
                .then()
                .log().all()
                .statusCode(200)
                .body("resultCode", equalTo(200))
                .body("message", equalTo("SUCCESS"))
                .body("data", notNullValue())
                .body("data", isA(List.class))
                .body("data.size()", greaterThan(0));
    }

    @Test(description = "CAT-002: 验证分类字段完整性")
    public void testCategoryFields() {
        given()
                .spec(requestSpec)
                .when()
                .get("/categories")
                .then()
                .statusCode(200)
                .body("data[0].categoryId", notNullValue())
                .body("data[0].categoryName", notNullValue())
                .body("data[0].categoryLevel", notNullValue());
    }
}

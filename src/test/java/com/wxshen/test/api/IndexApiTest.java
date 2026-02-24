package com.wxshen.test.api;

import com.wxshen.test.base.BaseApiTest;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class IndexApiTest extends BaseApiTest {
    @Test(description = "首页接口测试",dataProvider = "indexData")
    public void testIndexInfos(String endpoint, int expectedCode, String description){
        given()
                .spec(requestSpec)
                .when()
                .get(endpoint)
                .then()
                .log().all()
                .statusCode(200)
                .body("resultCode", equalTo(expectedCode));
    }

    @DataProvider(name = "indexData")
    public Object[][] indexData() {
        return new Object[][] {
                // endpoint, expectedCode, description
                {"/index-infos", 200, "获取首页数据成功"},
        };
    }

    @Test(description = "验证首页数据结构完整性", priority = 1)
    public void testIndexDataStructure() {
        given()
                .spec(requestSpec)
                .when()
                .get("/index-infos")
                .then()
                .log().all()
                .statusCode(200)
                .body("resultCode", equalTo(200))
                .body("message", equalTo("SUCCESS"))
                .body("data", notNullValue())
                .body("data.carousels", notNullValue())
                .body("data.hotGoodses", notNullValue())
                .body("data.newGoodses", notNullValue())
                .body("data.recommendGoodses", notNullValue());
    }


}

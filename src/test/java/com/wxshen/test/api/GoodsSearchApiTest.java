// src/test/java/com/wxshen/test/api/GoodsSearchApiTest.java
package com.wxshen.test.api;

import com.wxshen.test.base.BaseApiTest;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.util.List;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class GoodsSearchApiTest extends BaseApiTest {

    private String token;

    @BeforeClass
    public void login() {
        // 先登录获取 token
        String loginPayload = "{\n" +
                "  \"loginName\": \"13800138000\",\n" +
                "  \"passwordMd5\": \"e10adc3949ba59abbe56e057f20f883e\"\n" +
                "}";

        token = given()
                .spec(requestSpec)
                .body(loginPayload)
                .when()
                .post("/user/login")
                .then()
                .statusCode(200)
                .extract()
                .path("data");

        System.out.println("登录成功，Token: " + token);
    }

    @Test(description = "SRCH-001: 商品搜索 - 关键词搜索")
    public void testSearchByKeyword() {
        given()
                .spec(requestSpec)
                .header("token", token)  // ← 携带 token,在请求头中添加
                .param("keyword", "手机")
                .when()
                .get("/search")
                .then()
                .log().all()
                .statusCode(200)
                .body("resultCode", equalTo(200));
    }

    @Test(description = "SRCH-002: 商品搜索 - 分类筛选")
    public void testSearchByCategory() {
        given()
                .spec(requestSpec)
                .header("token", token)  // ← 携带 token
                .param("goodsCategoryId", 1)
                .when()
                .get("/search")
                .then()
                .log().all()
                .statusCode(200)
                .body("resultCode", equalTo(200));
    }

    @Test(description = "SRCH-003: 商品搜索 - 分页测试")
    public void testSearchWithPage() {
        given()
                .spec(requestSpec)
                .header("token", token)  // ← 携带 token
                .param("keyword", "手机")
                .param("page", 2)
                .when()
                .get("/search")
                .then()
                .log().all()
                .statusCode(200)
                .body("resultCode", equalTo(200));
    }

    @Test(description = "SRCH-004: 商品搜索 - 参数为空")
    public void testSearchWithNoParams() {
        given()
                .spec(requestSpec)
                .header("token", token)  // ← 携带 token
                .when()
                .get("/search")
                .then()
                .log().all()
                .statusCode(200)
                .body("resultCode", equalTo(500))
                .body("message", containsString("非法的搜索参数"));
    }

    @Test(description = "SRCH-005: 商品搜索 - 排序测试")
    public void testSearchWithOrderBy() {
        given()
                .spec(requestSpec)
                .header("token", token)  // ← 携带 token
                .param("keyword", "手机")
                .param("orderBy", "new")
                .when()
                .get("/search")
                .then()
                .log().all()
                .statusCode(200)
                .body("resultCode", equalTo(200));
    }

    @Test(description = "SRCH-006: 商品搜索 - 无结果")
    public void testSearchNoResult() {
        given()
                .spec(requestSpec)
                .header("token", token)  // ← 携带 token
                .param("keyword", "不存在的商品_xyz123")
                .when()
                .get("/search")
                .then()
                .log().all()
                .statusCode(200)
                .body("resultCode", equalTo(200))
                .body("data.list", isA(List.class))
                .body("data.list.size()", equalTo(0));
    }

    @Test(description = "SRCH-007: 验证搜索结果数据结构")
    public void testSearchResultStructure() {
        given()
                .spec(requestSpec)
                .header("token", token)  // ← 携带 token
                .param("keyword", "手机")
                .when()
                .get("/search")
                .then()
                .statusCode(200)
                .body("data", notNullValue())
                .body("data.list", notNullValue())
                .body("data.totalCount", notNullValue())
                .body("data.totalPage", notNullValue())
                .body("data.currPage", notNullValue());
    }

    @Test(description = "SRCH-008: 验证商品字段完整性")
    public void testGoodsFields() {
        given()
                .spec(requestSpec)
                .header("token", token)  // ← 携带 token
                .param("keyword", "手机")
                .when()
                .get("/search")
                .then()
                .statusCode(200)
                .body("data.list[0].goodsId", notNullValue())
                .body("data.list[0].goodsName", notNullValue())
                .body("data.list[0].sellingPrice", notNullValue())
                .body("data.list[0].goodsCoverImg", notNullValue());
    }
}
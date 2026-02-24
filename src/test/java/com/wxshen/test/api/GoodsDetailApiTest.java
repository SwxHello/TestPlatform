package com.wxshen.test.api;

import com.wxshen.test.base.BaseApiTest;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class GoodsDetailApiTest extends BaseApiTest {
    private String token;
    private Integer validGoodsId = 10010;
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

    @Test(description = "DETAIL-001: 商品详情 - 正常查询")
    public void testGoodsDetailSuccess() {
        given()
                .spec(requestSpec)
                .header("token", token)
                .when()
                .get("/goods/detail/{goodsId}", validGoodsId)
                .then()
                .log().all()
                .statusCode(200)
                .body("resultCode", equalTo(200))
                .body("message", equalTo("SUCCESS"));
    }

    @Test(description = "DETAIL-002: 商品详情 - ID 无效")
    public void testGoodsDetailInvalidId() {
        given()
                .spec(requestSpec)
                .header("token", token)
                .when()
                .get("/goods/detail/{goodsId}", -1)
                .then()
                .log().all()
                .statusCode(200)
                .body("resultCode", equalTo(500))
                .body("message", containsString("参数异常"));
    }

    @Test(description = "DETAIL-003: 商品详情 - ID 为 0 不存在")
    public void testGoodsDetailZeroId() {
        given()
                .spec(requestSpec)
                .header("token", token)
                .when()
                .get("/goods/detail/{goodsId}", 0)
                .then()
                .log().all()
                .statusCode(200)
                .body("resultCode", equalTo(500));
    }
    @Test(description = "DETAIL-004: 验证商品详情数据结构")
    public void testGoodsDetailStructure() {
        given()
                .spec(requestSpec)
                .header("token", token)
                .when()
                .get("/goods/detail/{goodsId}", validGoodsId)
                .then()
                .statusCode(200)
                .body("data", notNullValue())
                .body("data.goodsId", notNullValue())
                .body("data.goodsName", notNullValue())
                .body("data.goodsCoverImg", notNullValue())
                .body("data.goodsCarouselList", notNullValue());
    }

//    @Test(description = "DETAIL-005: 验证商品字段完整性")
//    public void testGoodsDetailFields() {
//        given()
//                .spec(requestSpec)
//                .header("token", token)
//                .when()
//                .get("/goods/detail/{goodsId}", validGoodsId)
//                .then()
//                .statusCode(200)
//                .body("data.goodsId", notNullValue())
//                .body("data.goodsName", notNullValue())
//                .body("data.goodsIntro", notNullValue())
////                .body("data.goodsDesc", notNullValue())
//                .body("data.originalPrice", notNullValue())
//                .body("data.sellingPrice", notNullValue())
//                .body("data.stockNum", notNullValue())
//                .body("data.tag", notNullValue());
//    }




}

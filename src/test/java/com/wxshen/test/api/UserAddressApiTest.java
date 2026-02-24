// src/test/java/com/wxshen/test/api/UserAddressApiTest.java
package com.wxshen.test.api;

import com.wxshen.test.base.BaseApiTest;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class UserAddressApiTest extends BaseApiTest {

    private String token;
    private Integer addressId = null;  // 动态获取的地址 ID

    @BeforeClass
    public void login() {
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

    @Test(description = "ADDR-001: 添加收货地址", priority = 1)
    public void testAddAddress() {
        String savePayload = "{\n" +
                "  \"userName\": \"测试用户\",\n" +
                "  \"userPhone\": \"13800138000\",\n" +
                "  \"defaultFlag\": 0,\n" +
                "  \"provinceName\": \"广东省\",\n" +
                "  \"cityName\": \"深圳市\",\n" +
                "  \"regionName\": \"南山区\",\n" +
                "  \"detailAddress\": \"测试路1号\"\n" +
                "}";

        given()
                .spec(requestSpec)
                .header("token", token)
                .body(savePayload)
                .when()
                .post("/address")
                .then()
                .log().all()
                .statusCode(200)
                .body("resultCode", equalTo(200))
                .body("message", equalTo("SUCCESS"));
    }

    @Test(description = "ADDR-002: 获取地址列表", priority = 2, dependsOnMethods = "testAddAddress")
    public void testGetAddressList() {
        String response = given()
                .spec(requestSpec)
                .header("token", token)
                .when()
                .get("/address")
                .then()
                .log().all()
                .statusCode(200)
                .body("resultCode", equalTo(200))
                .body("data", notNullValue())
                .body("data", isA(java.util.List.class))
                .body("data.size()", greaterThan(0))
                .extract()
                .response()
                .asString();

        // 动态提取第一个地址 ID（用于后续测试）
        addressId = given()
                .spec(requestSpec)
                .header("token", token)
                .when()
                .get("/address")
                .then()
                .extract()
                .path("data[0].addressId");

        System.out.println("提取到的地址 ID: " + addressId);
    }

    @Test(description = "ADDR-003: 获取地址详情", priority = 3, dependsOnMethods = "testGetAddressList")
    public void testGetAddressDetail() {
        given()
                .spec(requestSpec)
                .header("token", token)
                .when()
                .get("/address/{addressId}", addressId)
                .then()
                .log().all()
                .statusCode(200)
                .body("resultCode", equalTo(200))
                .body("data.addressId", equalTo(addressId.intValue()));
    }

    @Test(description = "ADDR-004: 获取默认地址", priority = 4)
    public void testGetDefaultAddress() {
        given()
                .spec(requestSpec)
                .header("token", token)
                .when()
                .get("/address/default")
                .then()
                .log().all()
                .statusCode(200)
                .body("resultCode", equalTo(200));
        // 注意：如果没有设置默认地址，可能 data 为 null，根据实际需求调整断言
    }

    @Test(description = "ADDR-005: 修改收货地址", priority = 5, dependsOnMethods = "testGetAddressList")
    public void testUpdateAddress() {
        String updatePayload = "{\n" +
                "  \"addressId\": " + 1 + ",\n" +
                "  \"userName\": \"测试用户修改\",\n" +
                "  \"userPhone\": \"13800138000\",\n" +
                "  \"defaultFlag\": 0,\n" +
                "  \"provinceName\": \"广东省\",\n" +
                "  \"cityName\": \"深圳市\",\n" +
                "  \"regionName\": \"南山区\",\n" +
                "  \"detailAddress\": \"测试路修改版\"\n" +
                "}";

        given()
                .spec(requestSpec)
                .header("token", token)
                .body(updatePayload)
                .when()
                .put("/address")
                .then()
                .log().all()
                .statusCode(200)
                .body("resultCode", equalTo(200))
                .body("message", equalTo("SUCCESS"));
    }

    @Test(description = "ADDR-006: 删除收货地址", priority = 6, dependsOnMethods = "testUpdateAddress")
    public void testDeleteAddress() {
        given()
                .spec(requestSpec)
                .header("token", token)
                .when()
                .delete("/address/{addressId}", addressId)
                .then()
                .log().all()
                .statusCode(200)
                .body("resultCode", equalTo(200))
                .body("message", equalTo("SUCCESS"));
    }

    @Test(description = "ADDR-007: 未登录访问地址", priority = 7)
    public void testGetAddressWithoutLogin() {
        given()
                .spec(requestSpec)
                .when()
                .get("/address")
                .then()
                .log().all()
                .statusCode(200)
                .body("resultCode", equalTo(416))
                .body("message", containsString("未登录"));
    }
}
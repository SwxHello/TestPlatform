// src/test/java/com/wxshen/test/api/OrderApiTest.java
package com.wxshen.test.api;

import com.wxshen.test.base.BaseApiTest;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@Feature("订单模块")
public class OrderApiTest extends BaseApiTest {

    private String token;
    private Integer testGoodsId = 10010;
    private Integer cartItemId = 2;
    private Integer addressId = 1;    // ⚠️ 请替换为数据库中实际的地址 ID
    private String orderNo = "17717745801848667";     // 生成的订单号
    private String finishOrderNo = "17717745801848667"; // 用于确认收货的订单号

    @BeforeClass
    @Story("登录准备")
    public void loginAndPrepareData() {
        // 1. 登录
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

        // 2. 清理购物车并添加测试商品
//        clearCart();
//        addToCart(testGoodsId, 1);
    }

    @Test(description = "ORD-001: 生成订单", priority = 1)
    @Story("订单创建")
    @Severity(SeverityLevel.CRITICAL)//用例严重程度
    public void testSaveOrder() {
        String savePayload = "{\n" +
                "  \"addressId\": " + addressId + ",\n" +
                "\"cartItemIds\": [" + cartItemId +"]\n" +
                "}";

        orderNo = given()
                .spec(requestSpec)
                .header("token", token)
                .body(savePayload)
                .when()
                .post("/saveOrder")
                .then()
                .log().all()
                .statusCode(200)
                .body("resultCode", equalTo(200))
                .body("message", equalTo("SUCCESS"))
                .extract()
                .path("data");

        System.out.println("生成的订单号: " + orderNo);
    }

    @Test(description = "ORD-002: 订单列表", priority = 2)//, dependsOnMethods = "testSaveOrder"
    @Severity(SeverityLevel.NORMAL)
    public void testOrderList() {
        given()
                .spec(requestSpec)
                .header("token", token)
                .param("page", 1)
                .when()
                .get("/order")
                .then()
                .log().all()
                .statusCode(200)
                .body("resultCode", equalTo(200))
                .body("data", notNullValue());
    }

    @Test(description = "ORD-003: 订单详情", priority = 3)// dependsOnMethods = "testSaveOrder"
    public void testOrderDetail() {
        given()
                .spec(requestSpec)
                .header("token", token)
                .when()
                .get("/order/{orderNo}", orderNo)
                .then()
                .log().all()
                .statusCode(200)
                .body("resultCode", equalTo(200))
                .body("data", notNullValue())
                .body("data.orderNo", equalTo(orderNo));
    }

    @Test(description = "ORD-004: 取消订单", priority = 4, dependsOnMethods = "testOrderDetail")
    public void testCancelOrder() {
        given()
                .spec(requestSpec)
                .header("token", token)
                .when()
                .put("/order/{orderNo}/cancel", orderNo)
                .then()
                .log().all()
                .statusCode(200)
                .body("resultCode", equalTo(200))
                .body("message", equalTo("SUCCESS"));
    }

    @Test(description = "ORD-005: 确认收货", priority = 5)
    public void testFinishOrder() {
        // 先创建一个新订单用于确认收货（因为已取消的订单不能收货）
//        clearCart();
//        addToCart(testGoodsId, 1);

        String savePayload = "{\n" +
                "  \"addressId\": " + addressId + ",\n" +
                "  \"cartItemIds\": \"" + cartItemId + "\"\n" +
                "}";

//        finishOrderNo = given()
//                .spec(requestSpec)
//                .header("token", token)
//                .body(savePayload)
//                .when()
//                .post("/saveOrder")
//                .then()
//                .statusCode(200)
//                .extract()
//                .path("data");

        System.out.println("用于收货的订单号: " + finishOrderNo);

        // 确认收货
        given()
                .spec(requestSpec)
                .header("token", token)
                .when()
                .put("/order/{orderNo}/finish", finishOrderNo)
                .then()
                .log().all()
                .statusCode(200)
                .body("resultCode", equalTo(200))
                .body("message", equalTo("SUCCESS"));
    }

    @Test(description = "ORD-006: 创建订单 - 购物车为空", priority = 6)
    public void testSaveOrderWithEmptyCart() {
        // 先清空购物车
        clearCart();

        String savePayload = "{\n" +
                "  \"addressId\": " + addressId + ",\n" +
                "  \"cartItemIds\": \"\"\n" +
                "}";

        given()
                .spec(requestSpec)
                .header("token", token)
                .body(savePayload)
                .when()
                .post("/saveOrder")
                .then()
                .log().all()
                .statusCode(200)
                .body("resultCode", not(equalTo(200)));
    }

    @Test(description = "ORD-007: 未登录访问订单", priority = 7)
    public void testGetOrderWithoutLogin() {
        given()
                .spec(requestSpec)
                .when()
                .get("/order")
                .then()
                .log().all()
                .statusCode(200)
                .body("resultCode", equalTo(416))
                .body("message", containsString("未登录"));
    }

    @Test(description = "ORD-004: 模拟支付成功", priority = 4)
    public void testPaySuccess() {
        given()
                .spec(requestSpec)
                .header("token", token)
                .param("orderNo", orderNo)
                .param("payType", 1)  // 1=支付宝，2=微信
                .when()
                .get("/paySuccess")
                .then()
                .log().all()
                .statusCode(200)
                .body("resultCode", equalTo(200))
                .body("message", equalTo("SUCCESS"));
    }

    @Test(description = "ORD-005: 支付 - 订单号不存在", priority = 5)
    public void testPayOrderNotExist() {
        given()
                .spec(requestSpec)
                .header("token", token)
                .param("orderNo", "ORDER_NOT_EXIST_123456")
                .param("payType", 1)
                .when()
                .get("/paySuccess")
                .then()
                .log().all()
                .statusCode(200)
                .body("resultCode", not(equalTo(200)));
    }


    // --- 辅助方法 ---

    private void clearCart() {
        try {
            java.util.List<Integer> ids = given()
                    .spec(requestSpec).header("token", token)
                    .when().get("/shop-cart")
                    .then().extract().path("data.cartItems.cartItemId");

            if (ids != null) {
                for (Integer id : ids) {
                    given().spec(requestSpec).header("token", token)
                            .when().delete("/shop-cart/{id}", id)
                            .then().statusCode(200);
                }
            }
        } catch (Exception e) { /* ignore */ }
    }

    private void addToCart(int goodsId, int count) {
        String payload = "{ \"goodsId\": " + goodsId + ", \"goodsCount\": " + count + " }";
        String response = given()
                .spec(requestSpec).header("token", token).body(payload)
                .when().post("/shop-cart")
                .then().statusCode(200)
                .log().all()
                .extract().response().asString();

        // 提取 cartItemId（根据实际响应结构调整）
        cartItemId = given()
                .spec(requestSpec).header("token", token)
                .when().get("/shop-cart")
                .then().extract().path("data.cartItems[0].cartItemId");
    }
}
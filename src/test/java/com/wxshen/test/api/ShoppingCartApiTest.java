package com.wxshen.test.api;

import com.wxshen.test.base.BaseApiTest;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class ShoppingCartApiTest extends BaseApiTest {
    private String token;
    private Integer testGoodsId = 10010;  // 测试商品 ID（请确保存在）
    private Integer cartItemId = null;    // 购物车项 ID（动态获取）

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

        // 测试前清理购物车
  //      clearCart();
    }

//    @AfterClass
//    public void tearDown() {
//        // 测试后清理购物车
//        clearCart();
//        System.out.println("测试完成，购物车已清理");
//    }

    /**
     * 清理购物车数据
     */
//    private void clearCart() {
//        try {
//            // 获取购物车列表
//            String response = given()
//                    .spec(requestSpec)
//                    .header("token", token)
//                    .when()
//                    .get("/shop-cart")
//                    .then()
//                    .statusCode(200)
//                    .extract()
//                    .response()
//                    .asString();
//
//            // 提取所有 cartItemId 并删除
//            java.util.List<Integer> cartItemIds = given()
//                    .spec(requestSpec)
//                    .header("token", token)
//                    .when()
//                    .get("/shop-cart")
//                    .then()
//                    .extract()
//                    .path("data.cartItems.cartItemId");
//
//            if (cartItemIds != null) {
//                for (Integer id : cartItemIds) {
//                    given()
//                            .spec(requestSpec)
//                            .header("token", token)
//                            .when()
//                            .delete("/shop-cart/{cartItemId}", id)
//                            .then()
//                            .statusCode(200);
//                    System.out.println("清理购物车项 ID: " + id);
//                }
//            }
//        } catch (Exception e) {
//            System.out.println("清理购物车失败: " + e.getMessage());
//        }
//    }
    @Test(description = "CART-001: 添加商品到购物车", priority = 1)
    public void testAddCartItem() {
        String addPayload = "{\n" +
                "  \"goodsId\": " + 10011 + ",\n" +
                "  \"goodsCount\": 3\n" +
                "}";

        given()
                .spec(requestSpec)
                .header("token", token)
                .body(addPayload)
                .when()
                .post("/shop-cart")
                .then()
                .log().all()
                .statusCode(200)
                .body("resultCode", equalTo(200))
                .body("message", equalTo("SUCCESS"));
    }

    @Test(description = "CART-002: 查看购物车列表", priority = 2)//dependsOnMethods = "testAddCartItem"
    public void testGetCartList() {
        String response = given()
                .spec(requestSpec)
                .header("token", token)
                .when()
                .get("/shop-cart")
                .then()
                .log().all()
                .statusCode(200)
                .body("resultCode", equalTo(200))
                .body("data", notNullValue())
                .extract()
                .response()
                .asString();

        // 简单提取第一个 cartItemId (实际可用 JSONPath 更精确提取)
        // 假设返回结构 data.cartItems[0].cartItemId
        try {
            cartItemId = given()
                    .spec(requestSpec)
                    .header("token", token)
                    .when()
                    .get("/shop-cart")
                    .then()
                    .extract()
                    .path("data.cartItems[0].cartItemId"); // 根据实际响应结构调整路径

            System.out.println("提取到的 cartItemId: " + cartItemId);
        } catch (Exception e) {
            System.out.println("未提取到 cartItemId，可能购物车为空或结构不同");
        }
    }

    @Test(description = "CART-003: 修改购物车商品数量", priority = 3, dependsOnMethods = "testGetCartList")
    public void testUpdateCartItem() {
        // 这里需要先获取 cartItemId，简化处理假设已知或使用上一个测试提取的值
        // 实际建议：在 testGetCartList 中提取并存储到成员变量

        String updatePayload = "{\n" +
                "  \"cartItemId\": " + (cartItemId != null ? cartItemId : 2) + ",\n" + // 注意：这里需要动态获取真实的 cartItemId
                "  \"goodsCount\": 5\n" +
                "}";

        given()
                .spec(requestSpec)
                .header("token", token)
                .body(updatePayload)
                .when()
                .put("/shop-cart")  // 注意是 PUT
                .then()
                .log().all()
                .statusCode(200)
                .body("resultCode", equalTo(200))
                .body("message", equalTo("SUCCESS"));
    }

    @Test(description = "CART-004: 删除购物车商品", priority = 5) //dependsOnMethods = "testUpdateCartItem"
    public void testDeleteCartItem() {
        // 同样需要真实的 cartItemId
        int deleteId = (cartItemId != null ? cartItemId : 2);

        given()
                .spec(requestSpec)
                .header("token", token)
                .when()
                .delete("/shop-cart/{cartItemId}", deleteId)
                .then()
                .log().all()
                .statusCode(200)
                .body("resultCode", equalTo(200))
                .body("message", equalTo("SUCCESS"));
    }

    @Test(description = "CART-005: 添加商品 - 数量超限", priority = 4)
    public void testAddCartItemExceedLimit() {
        String addPayload = "{\n" +
                "  \"cartItemId\": " + 2 + ",\n" +
                "  \"goodsCount\": 10000\n" +  // 假设限购 5 个
                "}";

        given()
                .spec(requestSpec)
                .header("token", token)
                .body(addPayload)
                .when()
                .put("/shop-cart")
                .then()
                .log().all()
                .statusCode(200)
                .body("resultCode", equalTo(500))
                .body("message", containsString("超出单个商品的最大购买数量"));
    }

    @Test(description = "CART-006: 未登录访问购物车", priority = 6)
    public void testGetCartWithoutLogin() {
        given()
                .spec(requestSpec)
                // 不携带 token
                .when()
                .get("/shop-cart")
                .then()
                .log().all()
                .statusCode(200)
                .body("resultCode", equalTo(416))
                .body("message", containsString("未登录"));
    }






}

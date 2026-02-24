package com.wxshen.test.api;

import com.wxshen.test.base.BaseApiTest;
import com.wxshen.test.utils.MD5Util;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import io.restassured.response.Response;
import static org.hamcrest.Matchers.*;

import static io.restassured.RestAssured.given;

public class LoginApiTest extends BaseApiTest {

    @Test(description = "用户登录测试", dataProvider = "loginData")
    public void testLogin(String loginName, String password, int expectedCode, String description) {
        String passwordMd5 = MD5Util.MD5Encode(password, "UTF-8");

        String loginPayload = "{\n" +
                "  \"loginName\": \"" + loginName + "\",\n" +
                "  \"passwordMd5\": \"" + passwordMd5 + "\"\n" +
                "}";

        given()
                .spec(requestSpec)
                .body(loginPayload)
                .when()
                .post("/user/login")
                .then()
                .log().all()
                .statusCode(200)
                .body("resultCode", equalTo(expectedCode));
    }

    @DataProvider(name = "loginData")
    public Object[][] loginData() {
        return new Object[][] {
                // loginName, password, expectedCode, description
                {"13800138000", "123456", 200, "正常登录"},
                {"13800138000", "wrongpassword", 500, "密码错误"},
                {"13800138001", "123456", 500, "用户不存在"},
                {"13800138000", "", 500, "密码为空"},
        };
    }

}
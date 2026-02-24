package com.wxshen.test.api;

import com.wxshen.test.base.BaseApiTest;
import com.wxshen.test.utils.MD5Util;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class RegisterApiTest extends BaseApiTest {
    @Test(description = "用户注册测试", dataProvider = "registerData")
    public void testRegister(String loginName, String password, int expectedCode, String description) {
        String passwordMd5 = MD5Util.MD5Encode(password, "UTF-8");

        String registerPayload = "{\n" +
                "  \"loginName\": \"" + loginName + "\",\n" +
                "  \"password\": \"" + passwordMd5 + "\"\n" +
                "}";

        given()
                .spec(requestSpec)
                .body(registerPayload)
                .when()
                .post("/user/register")
                .then()
                .log().all()
                .statusCode(200)    //断言状态码
                .body("resultCode", equalTo(expectedCode)); //验证响应体，检查返回的JSON中resultCode字段值是否等于预期的 expectedCode 参数
    }


    @DataProvider(name = "registerData")
    public Object[][] registerData(){
        return new Object[][] {
                {"13800138000", "123456", 200, "正常注册"},
                {"13800138000", "123456", 500, "手机号已存在"},
                {"12345", "12345", 500, "请输入正确的手机号"},
                {"13900139000", "", 500, "密码为空"},
        };
    }

}

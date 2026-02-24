// src/test/java/com/wxshen/test/performance/ApiPerformanceTest.java
package com.wxshen.test.performance;

import com.wxshen.test.base.PerformanceTestBase;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.annotations.Test;
import java.util.List;
import java.util.concurrent.*;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@Feature("性能测试 - 接口性能")
public class ApiPerformanceTest extends PerformanceTestBase {

    /**
     * PERF-001: 登录接口 - 响应时间测试
     */
    @Test(description = "PERF-001: 登录接口 - 响应时间测试")
    @Story("用户模块")
    @Severity(SeverityLevel.CRITICAL)
    public void testLoginResponseTime() {
        String loginPayload = "{\n" +
                "  \"loginName\": \"13800138000\",\n" +
                "  \"passwordMd5\": \"e10adc3949ba59abbe56e057f20f883e\"\n" +
                "}";

        long startTime = System.currentTimeMillis();

        given()
                .spec(perfSpec)
                .body(loginPayload)
                .when()
                .post("/user/login")
                .then()
                .statusCode(200)
                .body("resultCode", equalTo(200));

        long endTime = System.currentTimeMillis();
        long responseTime = endTime - startTime;

        assertResponseTime(responseTime, MAX_RESPONSE_TIME);
    }

    /**
     * PERF-002: 登录接口 - 并发测试
     */
    @Test(description = "PERF-002: 登录接口 - 并发测试")
    @Story("用户模块")
    @Severity(SeverityLevel.CRITICAL)
    public void testLoginConcurrency() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(CONCURRENT_USERS);
        CountDownLatch latch = new CountDownLatch(CONCURRENT_USERS);

        // ← 修正：使用 CopyOnWriteArrayList（线程安全的 List）
        List<Long> responseTimes = new CopyOnWriteArrayList<>();
        List<Boolean> successResults = new CopyOnWriteArrayList<>();

        String loginPayload = "{\n" +
                "  \"loginName\": \"13800138000\",\n" +
                "  \"passwordMd5\": \"e10adc3949ba59abbe56e057f20f883e\"\n" +
                "}";

        for (int i = 0; i < CONCURRENT_USERS; i++) {
            executor.submit(() -> {
                try {
                    long startTime = System.currentTimeMillis();

                    Response response = given()
                            .spec(perfSpec)
                            .body(loginPayload)
                            .when()
                            .post("/user/login");

                    long endTime = System.currentTimeMillis();
                    responseTimes.add(endTime - startTime);  // ← 直接添加 Long
                    successResults.add(response.statusCode() == 200);

                } catch (Exception e) {
                    successResults.add(false);
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await(30, TimeUnit.SECONDS);
        executor.shutdown();

        // 计算性能指标
        long avgTime = (long) responseTimes.stream().mapToLong(Long::longValue).average().orElse(0);
        long maxTime = responseTimes.stream().mapToLong(Long::longValue).max().orElse(0);
        long minTime = responseTimes.stream().mapToLong(Long::longValue).min().orElse(0);
        int successCount = (int) successResults.stream().filter(b -> b).count();

        System.out.println("========== 性能测试报告 ==========");
        System.out.println("并发用户数：" + CONCURRENT_USERS);
        System.out.println("平均响应时间：" + avgTime + "ms");
        System.out.println("最大响应时间：" + maxTime + "ms");
        System.out.println("最小响应时间：" + minTime + "ms");
        System.out.println("成功率：" + (double) successCount / CONCURRENT_USERS * 100 + "%");
        System.out.println("================================");

        assertResponseTime(avgTime, MAX_RESPONSE_TIME);
        assertSuccessRate(successCount, CONCURRENT_USERS, 95.0);
    }

    /**
     * PERF-003: 商品搜索接口 - 响应时间测试
     */
    @Test(description = "PERF-003: 商品搜索接口 - 响应时间测试")
    @Story("商品模块")
    @Severity(SeverityLevel.NORMAL)
    public void testSearchResponseTime() {
        long startTime = System.currentTimeMillis();

        given()
                .spec(perfSpec)
                .header("token", getValidToken())
                .param("keyword", "手机")
                .when()
                .get("/search")
                .then()
                .statusCode(200)
                .body("resultCode", equalTo(200));

        long endTime = System.currentTimeMillis();
        long responseTime = endTime - startTime;

        assertResponseTime(responseTime, MAX_RESPONSE_TIME);
    }

    /**
     * 获取有效 Token
     */
    private String getValidToken() {
        String loginPayload = "{\n" +
                "  \"loginName\": \"13800138000\",\n" +
                "  \"passwordMd5\": \"e10adc3949ba59abbe56e057f20f883e\"\n" +
                "}";

        return given()
                .spec(perfSpec)
                .body(loginPayload)
                .when()
                .post("/user/login")
                .then()
                .extract()
                .path("data");
    }
}
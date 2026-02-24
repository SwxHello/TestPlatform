// src/test/java/com/wxshen/test/base/PerformanceTestBase.java
package com.wxshen.test.base;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.specification.RequestSpecification;
import org.testng.annotations.BeforeClass;

public class PerformanceTestBase {

    protected RequestSpecification perfSpec;
    protected static final String BASE_URL = "http://localhost:28019/api/v1";

    // 性能指标阈值
    protected static final long MAX_RESPONSE_TIME = 500;  // 最大响应时间 500ms
    protected static final int CONCURRENT_USERS = 10;     // 并发用户数

    @BeforeClass
    public void setUp() {
        perfSpec = new RequestSpecBuilder()
                .setBaseUri(BASE_URL)
                .setContentType("application/json")
                .log(LogDetail.ALL)
                .build();
    }

    /**
     * 性能测试断言：响应时间（非静态方法）
     */
    protected void assertResponseTime(long time, long maxTime) {
        if (time > maxTime) {
            throw new AssertionError(
                    String.format("响应时间超时！期望 <%dms, 实际 %dms", maxTime, time)
            );
        }
        System.out.println("✓ 响应时间达标：" + time + "ms < " + maxTime + "ms");
    }

    /**
     * 性能测试断言：成功率（非静态方法）
     */
    protected void assertSuccessRate(int success, int total, double minRate) {
        double rate = (double) success / total * 100;
        if (rate < minRate) {
            throw new AssertionError(
                    String.format("成功率不达标！期望 >%.1f%%, 实际 %.1f%%", minRate, rate)
            );
        }
        System.out.println("✓ 成功率达标：" + rate + "% > " + minRate + "%");
    }
}
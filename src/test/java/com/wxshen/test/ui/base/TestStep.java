package com.wxshen.test.ui.base;

import java.util.HashMap;
import java.util.Map;

public class TestStep extends TestBase{
    private StepAction action;      // 操作类型
    private String locator;         // 元素定位
    private String value;           // 参数值
    private String expect;          // 期望值
    private String message;         // 错误信息

    private boolean failed = false;
    private String errorMessage;

    private Map<String, String> params = new HashMap<>();

    private TestCase testCase;  // 添加这行

    // 构造函数和getter/setter方法
    public StepAction getAction() { return action; }
    public void setAction(StepAction action) { this.action = action; }

    public String getLocator() { return locator; }
    public void setLocator(String locator) { this.locator = locator; }

    public String getValue() { return value; }
    public void setValue(String value) { this.value = value; }

    public String getExpect() { return expect; }
    public void setExpect(String expect) { this.expect = expect; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public Map<String, String> getParams() { return params; }
    public void setParams(Map<String, String> params) { this.params = params; }

    public String getParam(String key) {
        return params.get(key);
    }

    public void setParam(String key, String value) {
        params.put(key, value);
    }

    // 新增方法
    public boolean isFailed() { return failed; }
    public void setFailed(boolean failed) { this.failed = failed; }

    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }

    // 用于XML配置的参数
    public boolean shouldContinueOnFail() {
        return "true".equals(getParam("continueOnFail"));
    }

    // getter和setter
    public TestCase getTestCase() { return testCase; }
    public void setTestCase(TestCase testCase) { this.testCase = testCase; }

}

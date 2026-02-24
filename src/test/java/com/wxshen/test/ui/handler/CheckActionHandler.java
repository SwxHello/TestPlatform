package com.wxshen.test.ui.handler;

import com.wxshen.test.ui.base.TestStep;
import com.wxshen.test.utils.ScreenShotUtil;
import com.wxshen.test.utils.SeleniumUtil;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class CheckActionHandler implements ActionHandler{
    @Override
    public void execute(TestStep step) throws Exception {
        WebDriver driver = step.getWebDriver();
        String locator = step.getLocator();
        String expect = step.getExpect();
        String message = step.getMessage();
        String testName = step.getTestCase() != null ? step.getTestCase().getName() : "unknown";
        String stepName = step.getName();

        if (locator == null || locator.isEmpty()) {
            throw new IllegalArgumentException("定位符不能为空");
        }

        WebElement element = SeleniumUtil.getElement(driver, locator);
        String actual = element.getText();

        try {
            if (actual.contains(expect)) {
                System.out.println("【检查】验证通过: '" + expect + "' 在 '" + actual + "'");
            } else {
                // 检查点失败：自动截图
                String screenshotPath = ScreenShotUtil.takeScreenshot(driver, testName, stepName);

                String errorMsg = String.format(
                        "【检查失败】期望: '%s', 实际: '%s' %s",
                        expect, actual,
                        screenshotPath != null ? "- 截图: " + screenshotPath : ""
                );

                // 如果配置了不中断，记录错误但不抛出异常
                if ("true".equals(step.getParam("continueOnFail"))) {
                    System.err.println("【警告】" + errorMsg);
                    // 记录到测试结果中，但继续执行
                    step.setFailed(true);
                    step.setErrorMessage(errorMsg);
                } else {
                    throw new RuntimeException(errorMsg);
                }
            }
        } catch (Exception e) {
            // 捕获异常并截图
            String screenshotPath = ScreenShotUtil.takeScreenshot(driver, testName, stepName);
            String errorMsg = "【检查异常】" + e.getMessage() +
                    (screenshotPath != null ? " - 截图: " + screenshotPath : "");

            if ("true".equals(step.getParam("continueOnFail"))) {
                System.err.println("【警告】" + errorMsg);
                step.setFailed(true);
                step.setErrorMessage(errorMsg);
            } else {
                throw new RuntimeException(errorMsg, e);
            }
        }
    }
}

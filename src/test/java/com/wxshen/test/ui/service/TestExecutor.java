package com.wxshen.test.ui.service;

import com.wxshen.test.ui.base.StepAction;
import com.wxshen.test.ui.base.TestCase;
import com.wxshen.test.ui.base.TestStep;
import com.wxshen.test.ui.handler.ActionHandler;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;

import java.util.List;

public class TestExecutor {
    private WebDriver driver;
    private XmlTestParser parser;

    public TestExecutor() {
        this.parser = new XmlTestParser();
    }

    public void executeTest(String xmlFilePath) throws Exception {
        // 1. 初始化WebDriver
        initWebDriver();

        try {
            // 2. 解析XML测试用例
            TestCase testCase = parser.parse(xmlFilePath);
            System.out.println("【执行】开始执行测试: " + testCase.getName());

            // 3. 执行每个步骤
            List<TestStep> steps = testCase.getSteps();
            for (int i = 0; i < steps.size(); i++) {
                TestStep step = steps.get(i);
                System.out.println("【步骤 " + (i + 1) + "】" + step.getName());

                // 设置WebDriver到步骤中
                step.setWebDriver(driver);

                // 执行步骤
                executeStep(step);
            }

            System.out.println("【执行】测试完成: " + testCase.getName());

        } finally {
            // 4. 清理资源
            cleanup();
        }
    }

    private void initWebDriver() throws Exception {
//        System.setProperty("webdriver.chrome.driver", "你的chromedriver路径");
        driver = new EdgeDriver();
//        ChromeOptions options = new ChromeOptions();
//        options.addArguments("--headless"); // 可选：无头模式
//        driver = new ChromeDriver(options);
    }

    private void executeStep(TestStep step) throws Exception {
        StepAction action = step.getAction();
        if (action == null) {
            throw new IllegalArgumentException("步骤动作不能为空");
        }

        // 1. 获取对应的处理器类
        Class<?> handlerClass = action.getHandlerClass();
        if (handlerClass == null) {
            throw new IllegalArgumentException("未找到动作 [" + action.getKey() + "] 的处理器");
        }

        // 2. 创建处理器实例
        ActionHandler handler = (ActionHandler) handlerClass.newInstance();

        // 3. 执行处理器
        handler.execute(step);

        // 如果步骤失败但配置了继续执行，记录但不抛出异常
        if (step.isFailed() && step.shouldContinueOnFail()) {
            System.out.println("【跳过】步骤失败但继续执行: " + step.getName());
            // 继续执行下一个步骤
        }
    }

    private boolean keepBrowserOpen = false; // 默认关闭

    public void setKeepBrowserOpen(boolean keepBrowserOpen) {
        this.keepBrowserOpen = keepBrowserOpen;
    }

    private void cleanup() {
        if (driver != null) {
            if (keepBrowserOpen) {
                System.out.println("【提示】浏览器将保持打开状态，请手动关闭");
                // 不调用quit()，让浏览器保持打开
            } else {
                driver.quit();
                driver = null;
            }
        }
    }


    // 便捷方法：直接执行XML文件
    public static void main(String[] args) {
        try {
            TestExecutor executor = new TestExecutor();
            executor.setKeepBrowserOpen(true);
            executor.executeTest("src/test/resources/register_test.xml");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
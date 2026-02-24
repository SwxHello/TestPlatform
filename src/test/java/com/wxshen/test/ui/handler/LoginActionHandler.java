package com.wxshen.test.ui.handler;

import com.wxshen.test.ui.base.StepAction;
import com.wxshen.test.ui.base.TestStep;
import com.wxshen.test.utils.SeleniumUtil;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class LoginActionHandler implements ActionHandler{
    @Override
    public void execute(TestStep step) throws Exception {
        WebDriver driver = step.getWebDriver();
        String loginUrl = step.getValue();

        // 1. 打开登录页面
        if (loginUrl != null && !loginUrl.isEmpty()) {
            System.out.println("【登录】导航到: " + loginUrl);
            driver.get(loginUrl);
        }

        // 2. 输入用户名
        String usernameLocator = step.getParam("usernameLocator");
        String username = step.getParam("username");
        if (username != null && !username.isEmpty() && usernameLocator != null) {
            WebElement usernameField = SeleniumUtil.getElement(driver, usernameLocator);
            usernameField.clear();
            usernameField.sendKeys(username);
            System.out.println("【登录】输入用户名: " + username);
        }

        // 3. 输入密码
        String passwordLocator = step.getParam("passwordLocator");
        String password = step.getParam("password");
        if (password != null && !password.isEmpty() && passwordLocator != null) {
            WebElement passwordField = SeleniumUtil.getElement(driver, passwordLocator);
            passwordField.clear();
            passwordField.sendKeys(password);
            System.out.println("【登录】输入密码: ****");
        }


        // 2. 处理验证码（如果存在）
        String verifyType = step.getParam("verifyType");
        if (verifyType != null && !verifyType.isEmpty()) {
            System.out.println("【登录】检测到验证码，类型: " + verifyType);

            // 创建验证码步骤并执行
            TestStep verifyStep = new TestStep();
            verifyStep.setAction(StepAction.GET_VERIFY_CODE);
            verifyStep.setLocator(step.getParam("verifyImageLocator"));
            verifyStep.setParam("verifyInputLocator", step.getParam("verifyInputLocator"));
            verifyStep.setParam("verifyType", verifyType);
            verifyStep.setWebDriver(driver);

            VerifyCodeHandler verifyHandler = new VerifyCodeHandler();
            verifyHandler.execute(verifyStep);
        }

        // 4. 点击登录按钮
        String loginButtonLocator = step.getParam("loginButtonLocator");
        if (loginButtonLocator != null && !loginButtonLocator.isEmpty()) {
            WebElement loginButton = SeleniumUtil.getElement(driver, loginButtonLocator);
            loginButton.click();
            System.out.println("【登录】点击登录按钮");
        }

    }
}

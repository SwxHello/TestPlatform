package com.wxshen.test.ui.handler;

import com.wxshen.test.ui.base.TestStep;
import com.wxshen.test.utils.SeleniumUtil;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class InputActionHandler implements ActionHandler{
    @Override
    public void execute(TestStep step) throws Exception {
        WebDriver driver = step.getWebDriver();
        String locator = step.getLocator();
        String value = step.getValue();

        if (locator == null || locator.isEmpty()) {
            throw new IllegalArgumentException("定位符不能为空");
        }

        WebElement element = SeleniumUtil.getElement(driver, locator);
        element.clear();
        element.sendKeys(value);
        System.out.println("【输入】在 [" + locator + "] 输入: " + value);
    }
}

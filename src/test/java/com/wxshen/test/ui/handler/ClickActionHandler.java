package com.wxshen.test.ui.handler;

import com.wxshen.test.ui.base.TestStep;
import com.wxshen.test.utils.SeleniumUtil;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class ClickActionHandler implements ActionHandler{
    @Override
    public void execute(TestStep step) throws Exception {
        WebDriver driver = step.getWebDriver();
        String locator = step.getLocator();

        if (locator == null || locator.isEmpty()) {
            throw new IllegalArgumentException("定位符不能为空");
        }

        WebElement element = SeleniumUtil.getElement(driver, locator);
        element.click();
        System.out.println("【点击】点击元素: " + locator);
    }
}

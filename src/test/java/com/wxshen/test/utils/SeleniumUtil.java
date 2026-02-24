package com.wxshen.test.utils;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;

public class SeleniumUtil {
    // 解析定位符
    public static By parseLocator(String locator) {
        if (locator == null || locator.trim().isEmpty()) {
            throw new IllegalArgumentException("定位符不能为空");
        }

        int index = locator.indexOf("=");
        if (index <= 0) {
            throw new IllegalArgumentException("定位符格式错误，应为 type=value");
        }

        String type = locator.substring(0, index);
        String value = locator.substring(index + 1);

        switch (type.toLowerCase()) {
            case "id": return By.id(value);
            case "name": return By.name(value);
            case "xpath": return By.xpath(value);
            case "css": return By.cssSelector(value);
            case "class": return By.className(value);
            default:
                throw new IllegalArgumentException("不支持的定位类型: " + type);
        }
    }

    // 根据定位符获取元素
    public static WebElement getElement(WebDriver driver, String locator) throws Exception {
        return driver.findElement(parseLocator(locator));
    }

    // 等待元素可见
    public static void waitForElementVisible(WebDriver driver, String locator, int timeoutSeconds) {
        WebDriverWait wait = new WebDriverWait(driver,  Duration.ofSeconds(timeoutSeconds));
        wait.until(ExpectedConditions.visibilityOfElementLocated(parseLocator(locator)));
    }

}

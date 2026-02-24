package com.wxshen.test.ui.base;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;


public class TestBase {
    protected String id;
    protected String name;
    protected WebDriver webDriver;
    protected WebDriverWait webDriverWait;

    // getter和setter方法
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public WebDriver getWebDriver() { return webDriver; }
    public void setWebDriver(WebDriver webDriver) { this.webDriver = webDriver; }

    public WebDriverWait getWebDriverWait() { return webDriverWait; }
    public void setWebDriverWait(WebDriverWait webDriverWait) { this.webDriverWait = webDriverWait; }

}

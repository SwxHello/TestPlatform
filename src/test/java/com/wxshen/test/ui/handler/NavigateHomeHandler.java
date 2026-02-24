package com.wxshen.test.ui.handler;

import com.wxshen.test.ui.handler.ActionHandler;
import org.openqa.selenium.WebDriver;
import com.wxshen.test.ui.base.TestStep;

public class NavigateHomeHandler implements ActionHandler {
    @Override
    public void execute(TestStep step) throws Exception {
        WebDriver driver = step.getWebDriver();
        String url = step.getValue();
        if (url != null && !url.isEmpty()) {
            driver.get(url);
            System.out.println("【导航】打开页面: " + url);
        }
    }
}

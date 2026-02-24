package com.wxshen.test.utils;

import org.apache.commons.io.FileUtils;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ScreenShotUtil {
    public static String takeScreenshot(WebDriver driver, String testName, String stepName) {
        try {
            TakesScreenshot ts = (TakesScreenshot) driver;
            File source = ts.getScreenshotAs(OutputType.FILE);

            // 生成文件名：测试名_步骤名_时间.png
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String fileName = String.format("%s_%s_%s.png",
                    sanitizeFileName(testName),
                    sanitizeFileName(stepName),
                    timestamp);

            String screenshotPath = "screenshots/" + fileName;

            // 创建目录
            new File("screenshots").mkdirs();

            // 保存截图
            FileUtils.copyFile(source, new File(screenshotPath));

            System.out.println("【截图】已保存: " + screenshotPath);
            return screenshotPath;

        } catch (IOException e) {
            System.err.println("【错误】截图失败: " + e.getMessage());
            return null;
        }
    }

    private static String sanitizeFileName(String name) {
        return name.replaceAll("[\\\\/:*?\"<>|]", "_");
    }
}

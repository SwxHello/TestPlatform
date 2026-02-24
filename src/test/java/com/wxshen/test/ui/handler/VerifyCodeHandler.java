package com.wxshen.test.ui.handler;

import com.wxshen.test.ui.base.TestStep;
import com.wxshen.test.utils.SeleniumUtil;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.ArrayList;
import java.util.List;

public class VerifyCodeHandler implements ActionHandler{
    @Override
    public void execute(TestStep step) throws Exception {
        WebDriver driver = step.getWebDriver();

        // 1. 获取验证码容器定位符
        String containerLocator = step.getLocator();
        if (containerLocator == null || containerLocator.isEmpty()) {
            throw new IllegalArgumentException("验证码容器定位符不能为空");
        }

        // 2. 获取验证码输入框定位符
        String inputLocator = step.getParam("verifyInputLocator");
        if (inputLocator == null || inputLocator.isEmpty()) {
            throw new IllegalArgumentException("验证码输入框定位符不能为空");
        }

        System.out.println("【验证码】正在解析算术式验证码...");

        // 3. 获取所有span元素
        WebElement container = SeleniumUtil.getElement(driver, containerLocator);
        List<WebElement> spans = container.findElements(By.tagName("span"));

        // 4. 提取文本内容
        List<String> texts = new ArrayList<>();
        for (WebElement span : spans) {
            String text = span.getText().trim();
            if (!text.isEmpty()) {
                texts.add(text);
            }
        }

        System.out.println("【验证码】提取到的字符: " + texts);

        // 5. 解析算术表达式
        String verifyCode = parseArithmeticExpression(texts);
        System.out.println("【验证码】计算结果: " + verifyCode);

        // 6. 输入验证码
        WebElement verifyInput = SeleniumUtil.getElement(driver, inputLocator);
        verifyInput.clear();
        verifyInput.sendKeys(verifyCode);
        System.out.println("【验证码】已输入: " + verifyCode);
    }

    // 解析算术表达式
    private String parseArithmeticExpression(List<String> texts) {
        try {
            if (texts.isEmpty()) return "8888";

            // 关键改进：先合并连续的数字字符
            List<String> merged = mergeConsecutiveNumbers(texts);
            System.out.println("【合并后】: " + merged);

            // 现在应该得到: ["85", "-", "84"]
            if (merged.size() >= 3) {
                String num1 = merged.get(0);
                String operator = merged.get(1);
                String num2 = merged.get(2);

                if (isNumber(num1) && isNumber(num2)) {
                    int n1 = Integer.parseInt(num1);
                    int n2 = Integer.parseInt(num2);

                    switch (operator) {
                        case "+": return String.valueOf(n1 + n2);
                        case "-": return String.valueOf(n1 - n2);
                        case "*": return String.valueOf(n1 * n2);
                        case "/": return String.valueOf(n1 / n2);
                        default: break;
                    }
                }
            }

            return "8888";

        } catch (Exception e) {
            return "8888";
        }
    }

    // 合并连续的数字字符
    private List<String> mergeConsecutiveNumbers(List<String> texts) {
        List<String> result = new ArrayList<>();
        StringBuilder currentNumber = new StringBuilder();

        for (String text : texts) {
            if (isNumber(text)) {
                currentNumber.append(text);
            } else if (isOperator(text)) {
                // 如果前面有数字，先添加数字
                if (currentNumber.length() > 0) {
                    result.add(currentNumber.toString());
                    currentNumber.setLength(0);
                }
                result.add(text);
            } else {
                // 遇到非数字非运算符，处理前面的数字
                if (currentNumber.length() > 0) {
                    result.add(currentNumber.toString());
                    currentNumber.setLength(0);
                }
            }
        }

        // 处理最后的数字
        if (currentNumber.length() > 0) {
            result.add(currentNumber.toString());
        }

        return result;
    }

    // 判断是否为数字
    private boolean isNumber(String str) {
        if (str == null || str.isEmpty()) return false;
        return str.matches("\\d+");
    }

    // 判断是否为运算符
    private boolean isOperator(String str) {
        return str.equals("+") || str.equals("-") || str.equals("*") || str.equals("/");
    }

    // 简单计算（只支持两个数的运算）
    private String simpleCalculate(String expression) {
        String[] parts = expression.split(" ");
        if (parts.length >= 3) {
            try {
                double num1 = Double.parseDouble(parts[0]);
                String operator = parts[1];
                double num2 = Double.parseDouble(parts[2]);

                double result = 0;
                switch (operator) {
                    case "+": result = num1 + num2; break;
                    case "-": result = num1 - num2; break;
                    case "*": result = num1 * num2; break;
                    case "/": result = num1 / num2; break;
                    default: return "8888";
                }

                // 返回整数部分（验证码通常是整数）
                return String.valueOf((int)Math.round(result));
            } catch (Exception e) {
                return "8888";
            }
        }
        return "8888";
    }
}

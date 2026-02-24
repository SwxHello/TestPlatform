package com.wxshen.test.ui.service;

import com.wxshen.test.ui.base.StepAction;
import com.wxshen.test.ui.base.TestCase;
import com.wxshen.test.ui.base.TestStep;
import com.wxshen.test.ui.base.TestSuite;
import org.w3c.dom.*;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class XmlTestParser {

    public TestCase parse(String xmlFilePath) throws Exception {
        // 1. 加载XML文件
        File xmlFile = new File(xmlFilePath);
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document document = builder.parse(xmlFile);

        // 2. 解析根元素（假设根元素是testcase）
        Element root = document.getDocumentElement();

        // 创建TestCase对象
        TestCase testCase = new TestCase();
        testCase.setId(root.getAttribute("id"));
        testCase.setName(root.getAttribute("name"));

        // 3. 解析步骤
        List<TestStep> steps = new ArrayList<>();
        NodeList stepNodes = root.getElementsByTagName("step");

        for (int i = 0; i < stepNodes.getLength(); i++) {
            Node node = stepNodes.item(i);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element stepElement = (Element) node;
                TestStep step = parseStep(stepElement);
                steps.add(step);
            }
        }

        testCase.setSteps(steps);
        return testCase;
    }

    private TestStep parseStep(Element stepElement) {
        TestStep step = new TestStep();

        // 解析基本属性
        String actionAttr = stepElement.getAttribute("action");
        if (actionAttr != null && !actionAttr.isEmpty()) {
            step.setAction(StepAction.fromKey(actionAttr));
        }

        step.setValue(stepElement.getAttribute("value"));
        step.setLocator(stepElement.getAttribute("locator"));
        step.setName(stepElement.getAttribute("name"));
        step.setExpect(stepElement.getAttribute("expect"));
        step.setMessage(stepElement.getAttribute("message"));

        // 解析参数（自定义属性）
        Map<String, String> params = new HashMap<>();
        NamedNodeMap attributes = stepElement.getAttributes();

        for (int i = 0; i < attributes.getLength(); i++) {
            Node attr = attributes.item(i);
            String attrName = attr.getNodeName();
            String attrValue = attr.getNodeValue();

            // 跳过已处理的属性
            if (!attrName.equals("action") && !attrName.equals("value") &&
                    !attrName.equals("locator") && !attrName.equals("name") &&
                    !attrName.equals("expect") && !attrName.equals("message")) {
                params.put(attrName, attrValue);
            }
        }

        step.setParams(params);
        return step;
    }
}
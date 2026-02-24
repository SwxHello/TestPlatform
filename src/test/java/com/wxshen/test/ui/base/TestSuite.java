package com.wxshen.test.ui.base;

import java.util.ArrayList;
import java.util.List;

public class TestSuite {
    private String id;
    private String name;
    private List<TestCase> testCases = new ArrayList<>();

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public List<TestCase> getTestCases() { return testCases; }
    public void setTestCases(List<TestCase> testCases) { this.testCases = testCases; }

    public void addTestCase(TestCase testCase) {
        testCases.add(testCase);
    }
}

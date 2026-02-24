package com.wxshen.test.ui.base;

import java.util.List;

public class TestCase extends TestBase{
    private List<TestStep> steps;
    private boolean cancel;

    public List<TestStep> getSteps() { return steps; }
    public void setSteps(List<TestStep> steps) { this.steps = steps; }

    public boolean isCancel() { return cancel; }
    public void setCancel(boolean cancel) { this.cancel = cancel; }

    @Override
    public String toString() {
        return "TestCase " + getName() + " [steps=" + steps + "]";
    }
}

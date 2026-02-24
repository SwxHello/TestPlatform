package com.wxshen.test.ui.handler;

import com.wxshen.test.ui.base.TestStep;

public interface ActionHandler {
    void execute(TestStep step) throws Exception;
}

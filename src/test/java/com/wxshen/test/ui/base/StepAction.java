package com.wxshen.test.ui.base;

import com.wxshen.test.ui.handler.CheckActionHandler;
import com.wxshen.test.ui.handler.ClickActionHandler;
import com.wxshen.test.ui.handler.InputActionHandler;
import com.wxshen.test.ui.handler.VerifyCodeHandler;

import java.util.HashMap;
import java.util.Map;

public enum StepAction {
    // 登录注册相关
    LOGIN("login", "用户登录"),
    REGISTER("register", "用户注册"),
    LOGOUT("logout", "用户登出"),

    // 验证码相关
    GET_VERIFY_CODE("get-verify-code", "获取验证码"),
    INPUT_VERIFY_CODE("input-verify-code", "输入验证码"),

    // 登录相关（更新）
    LOGIN_WITH_VERIFY("login-with-verify", "带验证码登录"),

    // 商品相关
    SEARCH_GOODS("search-goods", "商品搜索"),
    VIEW_GOODS_DETAIL("view-goods-detail", "查看商品详情"),
    ADD_TO_CART("add-to-cart", "添加商品到购物车"),
    REMOVE_FROM_CART("remove-from-cart", "从购物车移除商品"),

    // 购物车相关
    VIEW_CART("view-cart", "查看购物车"),
    UPDATE_CART_QUANTITY("update-cart-quantity", "更新购物车商品数量"),
    CLEAR_CART("clear-cart", "清空购物车"),

    // 订单相关
    CREATE_ORDER("create-order", "创建订单"),
    VIEW_ORDERS("view-orders", "查看订单列表"),
    VIEW_ORDER_DETAIL("view-order-detail", "查看订单详情"),
    CANCEL_ORDER("cancel-order", "取消订单"),

    // 页面导航
    NAVIGATE_HOME("navigate-home", "导航到首页"),
    NAVIGATE_CATEGORY("navigate-category", "导航到分类页"),
    NAVIGATE_CART("navigate-cart", "导航到购物车页"),
    NAVIGATE_ORDER("navigate-order", "导航到订单页"),

    // 公共操作
    CLICK("click", "点击元素"),
    INPUT("input", "输入文本"),
    CHECK("check", "检查元素内容"),
    WAIT("wait", "等待操作");



    private final String key;
    private final String desc;
    private Class<?> handlerClass;

    private static final Map<String, StepAction> actionMap = new HashMap<>();

    static {
        for (StepAction action : values()) {
            actionMap.put(action.key, action);

            // 注册处理器
            switch (action.key) {
                case "navigate-home":
                    action.setHandlerClass(com.wxshen.test.ui.handler.NavigateHomeHandler.class);
                    break;
                case "input":
                    action.setHandlerClass(InputActionHandler.class);
                    break;
                case "click":
                    action.setHandlerClass(ClickActionHandler.class);
                    break;
                case "check":
                    action.setHandlerClass(CheckActionHandler.class);
                    break;
                case "get-verify-code":
                    action.setHandlerClass(VerifyCodeHandler.class);
                    break;
            }
        }
    }

    StepAction(String key, String desc) {
        this.key = key;
        this.desc = desc;
    }

    public static StepAction fromKey(String key) {
        return actionMap.get(key);
    }

    public String getKey() { return key; }
    public String getDesc() { return desc; }
    public Class<?> getHandlerClass() { return handlerClass; }
    public void setHandlerClass(Class<?> handlerClass) { this.handlerClass = handlerClass; }


}

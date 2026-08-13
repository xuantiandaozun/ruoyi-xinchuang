package com.xc.common.core;

/**
 * 统一响应。界面与 API 都用业务语义，不把驱动或方言细节返回给操作员。
 */
public class AjaxResult {

    private int code;
    private String msg;
    private Object data;

    public static AjaxResult ok() {
        return ok("操作成功", null);
    }

    public static AjaxResult ok(String msg, Object data) {
        AjaxResult r = new AjaxResult();
        r.code = 200;
        r.msg = msg;
        r.data = data;
        return r;
    }

    public static AjaxResult fail(String msg) {
        AjaxResult r = new AjaxResult();
        r.code = 500;
        r.msg = msg;
        return r;
    }

    public int getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }

    public Object getData() {
        return data;
    }
}

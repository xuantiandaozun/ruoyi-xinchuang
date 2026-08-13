package com.xc.framework.web;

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
        return fail(500, msg);
    }

    public static AjaxResult fail(int code, String msg) {
        AjaxResult r = new AjaxResult();
        r.code = code;
        r.msg = msg;
        return r;
    }

    public static AjaxResult unauthorized(String msg) {
        return fail(401, msg);
    }

    public static AjaxResult forbidden(String msg) {
        return fail(403, msg);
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

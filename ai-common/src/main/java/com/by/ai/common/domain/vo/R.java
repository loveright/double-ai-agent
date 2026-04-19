package com.by.ai.common.domain.vo;

import lombok.Data;

/**
 * @author zhouboyang
 * @description: 统一返回实体定义
 * @date 2026/4/19 12:22
 */
@Data
public class R<T> {
    private Integer code;
    private String msg;
    private T data;

    public static <T> R<T> success() {
        R<T> r = new R<>();
        r.setCode(200);
        r.setMsg("success");
        return r;
    }

    public static <T> R<T> success(T data) {
        R<T> r = new R<>();
        r.setCode(200);
        r.setMsg("success");
        r.setData(data);
        return r;
    }


    public static <T> R<T> success(String msg, T data) {
        R<T> r = new R<>();
        r.setCode(200);
        r.setMsg(msg);
        r.setData(data);
        return r;
    }


    public static <T> R<T> fail() {
        R<T> r = new R<>();
        r.setCode(500);
        r.setMsg("fail");
        return r;
    }

    public static <T> R<T> fail(Integer code) {
        R<T> r = new R<>();
        r.setCode(code);
        r.setMsg("fail");
        return r;
    }


    public static <T> R<T> fail(T data) {
        R<T> r = new R<>();
        r.setCode(500);
        r.setMsg("fail");
        r.setData(data);
        return r;
    }

    public static <T> R<T> fail(String msg,T data) {
        R<T> r = new R<>();
        r.setCode(500);
        r.setMsg(msg);
        r.setData(data);
        return r;
    }


}

package com.project.lib.net.exception;

/**
 * 自定义服务器错误
 */
public class ServerException extends RuntimeException {
    private final int code;
    private final String msg;
    private final String data;

    public ServerException(int code, String msg) {
        this(code, msg, "");
    }

    public ServerException(int code, String msg, String data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }


    public int getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }

    public String getData() {
        return data;
    }
}

package com.xc.common.exception;

/**
 * 业务失败。消息给操作员看，不要带驱动或 SQL 细节。
 */
public class ServiceException extends RuntimeException {

    public ServiceException(String message) {
        super(message);
    }
}

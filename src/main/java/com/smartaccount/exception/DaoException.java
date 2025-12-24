package com.smartaccount.exception;

/**
 * 数据访问层异常类
 * 用于封装DAO操作过程中出现的异常
 */
public class DaoException extends RuntimeException {

    private static final long serialVersionUID = 1L;
    private String errorCode;

    public DaoException() {
        super();
    }

    public DaoException(String message) {
        super(message);
    }

    public DaoException(String message, Throwable cause) {
        super(message, cause);
    }

    public DaoException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public DaoException(String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }

    @Override
    public String toString() {
        return "DaoException{" +
                "errorCode='" + errorCode + '\'' +
                "message='" + getMessage() + '\'' +
                '}';
    }
}
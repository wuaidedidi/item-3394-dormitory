package com.dormitory.config;

import com.dormitory.common.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.sql.SQLIntegrityConstraintViolationException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.OK)
    public Result<?> handleValidationException(MethodArgumentNotValidException e) {
        FieldError fieldError = e.getBindingResult().getFieldError();
        String message = fieldError != null ? fieldError.getDefaultMessage() : "参数校验失败";
        logger.warn("参数校验失败: {}", message);
        return Result.error(message);
    }

    @ExceptionHandler(BindException.class)
    @ResponseStatus(HttpStatus.OK)
    public Result<?> handleBindException(BindException e) {
        FieldError fieldError = e.getBindingResult().getFieldError();
        String message = fieldError != null ? fieldError.getDefaultMessage() : "参数绑定失败";
        logger.warn("参数绑定失败: {}", message);
        return Result.error(message);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.OK)
    public Result<?> handleIllegalArgumentException(IllegalArgumentException e) {
        logger.warn("业务校验失败: {}", e.getMessage());
        return Result.error(e.getMessage());
    }

    @ExceptionHandler(SQLIntegrityConstraintViolationException.class)
    @ResponseStatus(HttpStatus.OK)
    public Result<?> handleSQLConstraintException(SQLIntegrityConstraintViolationException e) {
        String message = e.getMessage();
        logger.error("数据库约束冲突: {}", message);
        if (message != null && message.contains("Duplicate entry")) {
            String value = extractDuplicateValue(message);
            return Result.error("数据'" + value + "'已存在，请勿重复添加");
        }
        if (message != null && message.contains("foreign key constraint")) {
            return Result.error("该记录存在关联数据，无法执行此操作");
        }
        return Result.error("数据操作冲突，请检查输入数据");
    }

    @ExceptionHandler(RuntimeException.class)
    @ResponseStatus(HttpStatus.OK)
    public Result<?> handleRuntimeException(RuntimeException e) {
        logger.error("运行时异常: ", e);
        return Result.error(500, e.getMessage() != null ? e.getMessage() : "服务器内部错误");
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.OK)
    public Result<?> handleException(Exception e) {
        logger.error("系统异常: ", e);
        return Result.error(500, "服务器错误，请稍后重试");
    }

    private String extractDuplicateValue(String message) {
        try {
            int start = message.indexOf("'") + 1;
            int end = message.indexOf("'", start);
            if (start > 0 && end > start) {
                return message.substring(start, end);
            }
        } catch (Exception ignored) {
        }
        return "";
    }
}

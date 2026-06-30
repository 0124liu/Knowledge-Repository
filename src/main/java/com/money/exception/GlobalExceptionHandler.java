package com.money.exception;



import com.money.pojo.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {


    @ExceptionHandler
    public Result handleException(Exception e) {
        log.error("服务器发生异常:{}", e);
        return Result.err("出错了~");
    }

    @ExceptionHandler
    public Result handleDuplicateKeyException(DuplicateKeyException e) {
        log.error("服务器发生异常:{}", e);
        String message = e.getMessage();
        int i = message.lastIndexOf("Duplicate entry");
        String str = message.substring(i);
        String[] split = str.split(" ");

        return Result.err(split[2] + "已存在~");
    }
}

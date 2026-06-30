package com.money.pojo;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Result {
    private Integer code;
    private String message;
    private Object data;

    public static Result success() {
        Result result = new Result();
        result.code = 1;
        result.message = "success";
        return result;
    }

    public static Result success(Object object) {
        Result result = success();
        result.data = object;
        return result;
    }

    public static Result err(String  message) {
        Result result = new Result();
        result.code = 0;
        result.message = "error";
        result.data = message;
        return result;
    }


}

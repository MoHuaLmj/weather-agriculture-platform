package com.pps.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author 皮皮史
 * @version 1.0
 */
@NoArgsConstructor
@AllArgsConstructor
@Data
public class Result {
    private Integer code;
    private String msg;
    private Object data;

    public static Result success(Object object){
        return new Result(1, "success", object);
    }

    public static Result success(){return new Result(1, "success", null);}


    public static Result error(String msg){return new Result(0, msg, null);}

}
package org.example.lotterysystem.common.pojo;

import lombok.Data;
import org.example.lotterysystem.common.errorcode.ErrorCode;
import org.example.lotterysystem.common.errorcode.GlobalErrorCodeConstants;
import java.io.Serializable;


@Data
public class CommonResult<T> implements Serializable {
    //错误码
    private int code;
    //返回数据
    private T data;
    //错误码描述
    private String message;
    //成功的话
    public static <T> CommonResult<T> success(T data) {
        CommonResult<T> result = new CommonResult<T>();
        //成功的错误码默认为200
        result.code= GlobalErrorCodeConstants.SUCCESS.getCode();
        //成功要返回的数据
        result.data=data;
        //成功错误描述为空也可以是成功描述
        result.message="成功";
        return result;
    }
    //出现异常
    public static <T> CommonResult<T> error(int code, String message) {

        if (code == GlobalErrorCodeConstants.SUCCESS.getCode()) {
            throw new IllegalArgumentException("错误码不能使用成功码");
        }


        CommonResult<T> result = new CommonResult<T>();
        result.code=code;
        result.message=message;
        return result;
    }
    public static <T> CommonResult<T> error(ErrorCode errorCode) {
        return error(errorCode.getCode(), errorCode.getMessage());
    }
}

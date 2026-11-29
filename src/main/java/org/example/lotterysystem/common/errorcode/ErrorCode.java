package org.example.lotterysystem.common.errorcode;

import lombok.Data;

@Data
public class ErrorCode {
    //状态码
    private final int code;
    //错误状态描述
    private final String message;

    public  ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
}

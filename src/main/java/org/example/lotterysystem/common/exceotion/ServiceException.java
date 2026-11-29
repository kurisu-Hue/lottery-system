package org.example.lotterysystem.common.exceotion;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.example.lotterysystem.common.errorcode.ErrorCode;
@Data
@EqualsAndHashCode(callSuper=true)
public class ServiceException extends RuntimeException {
    //异常的错误码
    int code;
    //异常的错误描述
    String message;

    public ServiceException() {
    }

    public ServiceException(int code, String message) {
        this.code = code;
        this.message = message;
    }
    //为了以后可以直接传类
    public ServiceException(ErrorCode errorCode) {
        this.code = errorCode.getCode();
        this.message = errorCode.getMessage();
    }
}

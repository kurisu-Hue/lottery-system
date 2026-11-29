package org.example.lotterysystem.common.exceotion;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.example.lotterysystem.common.errorcode.ErrorCode;
//@Date只生成自己的equals hashcode,不会写父类的
@Data
//要加上这个才可以
@EqualsAndHashCode(callSuper=true)
public class ControllerException extends RuntimeException {
    //异常的错误码
    int code;
    //异常的错误描述
    String message;
/*
* 为了序列化必须要无参构造函数
* */
    public ControllerException() {
    }

    public ControllerException(int code, String message) {
        this.code = code;
        this.message = message;
    }
    //为了以后可以直接传类
    public ControllerException(ErrorCode error) {
        this.code = error.getCode();
        this.message = error.getMessage();
    }
}

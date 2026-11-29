package org.example.lotterysystem.controller.result;

import lombok.Data;

import java.io.Serializable;

@Data
public class UserBaseInfoResult implements Serializable {
    /**
     * 用户id
     */
    private Long userId;
    /**
     * 用户姓名
     */
    private String userName;
    /**
     * 身份
     */
    private String identity;

}

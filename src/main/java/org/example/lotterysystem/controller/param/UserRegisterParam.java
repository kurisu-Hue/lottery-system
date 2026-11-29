package org.example.lotterysystem.controller.param;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serializable;
@Data
public class UserRegisterParam implements Serializable {
    /**
     *⽤⼾姓名*/
    @NotBlank(message = "⽤⼾姓名不能为空！")
    private String name;
/**
 *
 ⽤⼾邮箱*/
    @NotBlank(message = "⽤⼾邮箱不能为空！")
    private String mail;
/**
 *
 ⽤⼾电话号码*/
    @NotBlank(message = "⽤⼾电话号码不能为空！")
    private String phoneNumber;
    /**
     *
     登录密码普通⽤⼾不设置密码*⾝份*
     */
    private String password;
    /*
    * 身份信息
    * */
    private String identity;

    /**
     * 短信验证码
     * <p>
     * 普通用户自助注册时必填（服务层校验，不在这里用 @NotBlank，
     * 因为管理员在后台建号时不需要验证码）
     */
    private String verificationCode;

}

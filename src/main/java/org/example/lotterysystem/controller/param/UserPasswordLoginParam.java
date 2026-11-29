package org.example.lotterysystem.controller.param;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class UserPasswordLoginParam extends UserLoginParam{
    /**
     * 邮箱或者手机号
     */
    @NotBlank(message = "邮箱或者手机号不能为空")
    private String loginName;
    @NotBlank(message = "登陆密码不能为空")
    private String password;

}

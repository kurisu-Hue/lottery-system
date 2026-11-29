package org.example.lotterysystem.service;

import org.example.lotterysystem.controller.param.UserLoginParam;
import org.example.lotterysystem.controller.param.UserRegisterParam;
import org.example.lotterysystem.service.dto.UserDTO;
import org.example.lotterysystem.service.dto.UserLoginDTO;
import org.example.lotterysystem.service.dto.UserRegisterDTO;
import org.example.lotterysystem.service.enums.UserIdentityEnum;

import java.util.List;

public interface UserService {
    /*
     * 校验用户信息
     * */

    /*
     * 密码和手机号加密
     * */

    /*保存用户信息
     *
     **/

    /*
     * 构造返回
     * */
    UserRegisterDTO register(UserRegisterParam param);

    /**
     * 注册（可以跳过短信验证码校验）
     * <p>
     * 管理员在后台给他人建号时，拿不到对方手机的验证码，所以由调用方指明跳过
     *
     * @param param                  注册信息
     * @param skipVerificationCode   true 表示不校验短信验证码（仅限管理员操作）
     */
    UserRegisterDTO register(UserRegisterParam param, boolean skipVerificationCode);

    UserLoginDTO login(UserLoginParam param);

    List<UserDTO> findUserList(UserIdentityEnum identity);
}

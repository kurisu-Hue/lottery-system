package org.example.lotterysystem.controller;

import cn.hutool.core.swing.ScreenUtil;
import cn.hutool.core.util.StrUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.example.lotterysystem.common.Util.JWTUtil;
import org.example.lotterysystem.common.Util.JacksonUtil;
import org.example.lotterysystem.common.annotation.RequireAdmin;
import org.example.lotterysystem.common.errorcode.ControllerErrorCodeConstants;
import org.example.lotterysystem.common.exceotion.ControllerException;
import org.example.lotterysystem.common.pojo.CommonResult;
import org.example.lotterysystem.controller.param.ShortMessageLoginParam;
import org.example.lotterysystem.controller.param.UserPasswordLoginParam;
import org.example.lotterysystem.controller.param.UserRegisterParam;
import org.example.lotterysystem.controller.result.UserBaseInfoResult;
import org.example.lotterysystem.controller.result.UserLoginResult;
import org.example.lotterysystem.controller.result.UserRegisterResult;
import org.example.lotterysystem.service.UserService;
import org.example.lotterysystem.service.VerificationCodeService;
import org.example.lotterysystem.service.dto.UserDTO;
import org.example.lotterysystem.service.dto.UserLoginDTO;
import org.example.lotterysystem.service.dto.UserRegisterDTO;
import org.example.lotterysystem.service.enums.UserIdentityEnum;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RestController
public class UserController {
    private static final Logger logger = LoggerFactory.getLogger(UserController.class);
    @Autowired
    private UserService userService;
    @Autowired
    private VerificationCodeService verificationCodeService;

    //用户注册
    @RequestMapping("/register")
    public CommonResult<UserRegisterResult> userRegister(@Validated @RequestBody UserRegisterParam param,
                                                         HttpServletRequest request) {
        //序列化打印日志
        log.info("UserRegister param = {}", JacksonUtil.writeValueAsString(param));

        //谁在调这个接口：解析 token，判断是不是已登录的管理员
        //（/register 在拦截器排除列表里，所以这里自己解析一次）
        Claims claims = JWTUtil.parseJWT(request.getHeader("user_token"));
        boolean operatorIsAdmin = claims != null
                && UserIdentityEnum.ADMIN.name().equalsIgnoreCase(
                        String.valueOf(claims.get("identity")));

        //管理员账号只能由已登录的管理员创建，普通用户/匿名请求一律拒绝
        if (UserIdentityEnum.ADMIN.name().equalsIgnoreCase(param.getIdentity()) && !operatorIsAdmin) {
            log.warn("非管理员尝试注册管理员账号，phone={}", param.getPhoneNumber());
            throw new ControllerException(ControllerErrorCodeConstants.ADMIN_REGISTER_FORBIDDEN);
        }

        //管理员后台建号时跳过短信验证码（拿不到对方手机的验证码）
        UserRegisterDTO userRegisterDTO = userService.register(param, operatorIsAdmin);
        //把DTO转为UserRegisterResult
        return CommonResult.success(convertToRegisterResult(userRegisterDTO));
    }

    @RequestMapping("/verification-code/send")
    public CommonResult<Boolean> sendVerificationCode(String phoneNumber){
        log.info("sendVerificationCode phoneNumber = {}", phoneNumber);
        verificationCodeService.sendVerificationCode(phoneNumber);
        return CommonResult.success(Boolean.TRUE);
    }

    @RequestMapping("/password/login")
    public CommonResult<UserLoginResult> userLogin(@Validated @RequestBody UserPasswordLoginParam param){
        log.info("userLogin param = {}", JacksonUtil.writeValueAsString(param));
        UserLoginDTO userLoginDTO=userService.login(param);
        return  CommonResult.success(convertToLoginResult(userLoginDTO));

    }

    @RequestMapping("/message/login")
    public CommonResult<UserLoginResult> shortMessageLogin(@Validated @RequestBody ShortMessageLoginParam param){
        log.info("shortMessageLogin ShortMessageLoginParam = {}", JacksonUtil.writeValueAsString(param));
        UserLoginDTO userLoginDTO=userService.login(param);
        return  CommonResult.success(convertToLoginResult(userLoginDTO));

    }
    @RequireAdmin("仅管理员可以查看人员列表")
@RequestMapping("/base-user/find-list")
    public CommonResult<List<UserBaseInfoResult>> findUserBaseInfoList(String identity){
        log.info("findUserBaseInfoList identity = {}", identity);
        List<UserDTO> userDTOList=userService.findUserList(UserIdentityEnum.fromName(identity));
        return  CommonResult.success(convertToFindUserListResult(userDTOList));
    }

    private List<UserBaseInfoResult> convertToFindUserListResult(List<UserDTO> userDTOList) {
        if(userDTOList==null){
            return Arrays.asList();
        }
        return userDTOList.stream().map(userDTO->{
            UserBaseInfoResult userBaseInfoResult = new UserBaseInfoResult();
            userBaseInfoResult.setUserId(userDTO.getUserId());
            userBaseInfoResult.setUserName(userDTO.getUserName());
            userBaseInfoResult.setIdentity(userDTO.getIdentity().name());
            return userBaseInfoResult;
        }).collect(Collectors.toList());


    }


    private UserLoginResult convertToLoginResult(UserLoginDTO userLoginDTO) {
        if (userLoginDTO == null) {
            throw new ControllerException(ControllerErrorCodeConstants.LOGIN_ERROR);
        }
        UserLoginResult userLoginResult = new UserLoginResult();
        userLoginResult.setToken(userLoginDTO.getToken());
        userLoginResult.setIdentity(userLoginDTO.getIdentity().name());
        return userLoginResult;
    }




    private UserRegisterResult convertToRegisterResult(UserRegisterDTO userRegisterDTO) {
        if(userRegisterDTO == null) {
            throw new ControllerException(ControllerErrorCodeConstants.REGISTER_ERROR);
        }
        UserRegisterResult result = new UserRegisterResult();
        result.setUserId(userRegisterDTO.getUserId());
        return  result;
    }

}

package org.example.lotterysystem.service.Impl;
import org.apache.commons.codec.digest.DigestUtils;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import jakarta.annotation.Resource;
import org.example.lotterysystem.common.Util.JWTUtil;
import org.example.lotterysystem.common.Util.RegexUtil;
import org.example.lotterysystem.common.errorcode.ServiceErrorCodeConstants;
import org.example.lotterysystem.common.exceotion.ServiceException;
import org.example.lotterysystem.controller.param.ShortMessageLoginParam;
import org.example.lotterysystem.controller.param.UserLoginParam;
import org.example.lotterysystem.controller.param.UserPasswordLoginParam;
import org.example.lotterysystem.controller.param.UserRegisterParam;
import org.example.lotterysystem.dao.dataobject.Encrypt;
import org.example.lotterysystem.dao.dataobject.UserDO;
import org.example.lotterysystem.dao.handler.EncryptTypeHandler;
import org.example.lotterysystem.dao.mapper.UserMapper;
import org.example.lotterysystem.service.UserService;
import org.example.lotterysystem.service.VerificationCodeService;
import org.example.lotterysystem.service.dto.UserDTO;
import org.example.lotterysystem.service.dto.UserLoginDTO;
import org.example.lotterysystem.service.dto.UserRegisterDTO;
import org.example.lotterysystem.service.enums.UserIdentityEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


@Service
public class UserServiceImpl implements UserService {

    @Resource
    private UserMapper userMapper;
@Autowired
    private VerificationCodeService verificationCodeService;



    /*
     * 校验用户信息 -> 密码手机号加密 -> 保存用户信息 -> 构造返回
     * */
    @Override
    public UserRegisterDTO register(UserRegisterParam param) {
        return register(param, false);
    }

    @Override
    public UserRegisterDTO register(UserRegisterParam param, boolean skipVerificationCode) {
        //校验注册
        checkRegisterInfo(param, skipVerificationCode);

        //加密私密数据
        UserDO userDO = new UserDO();
        userDO.setUserName(param.getName());
        userDO.setEmail(param.getMail());
        userDO.setPhoneNumber(new Encrypt(param.getPhoneNumber()));
        userDO.setIdentity(param.getIdentity());
        if(StringUtils.hasText(param.getPassword())) {
            userDO.setPassword(DigestUtils.sha256Hex(param.getPassword()));
        }


        // 保存数据
        userMapper.insert(userDO);


        UserRegisterDTO userRegisterDTO = new UserRegisterDTO();
        //insert 后自增主键会回填到 userDO，直接取真实 id
        userRegisterDTO.setUserId(userDO.getId());
        return userRegisterDTO;
    }

    @Override
    public UserLoginDTO login(UserLoginParam param) {
        UserLoginDTO  userLoginDTO = null;
        if(param instanceof UserPasswordLoginParam loginParam) {
            userLoginDTO=loginByPassword(loginParam);

        } else if (param instanceof ShortMessageLoginParam loginParam) {
            userLoginDTO = loginByShortMessage(loginParam);
        }else{
            throw new ServiceException(ServiceErrorCodeConstants.LOGIN_INFO_NOT_EXIST);
        }
        return userLoginDTO;
    }

    @Override
    public List<UserDTO> findUserList(UserIdentityEnum identity) {
        String identityString =null==identity?null:identity.name();
        //查表
        List<UserDO> userDOList=userMapper.selectList(
                Wrappers.<UserDO>lambdaQuery()
                        .eq(StringUtils.hasText(identityString), UserDO::getIdentity, identityString)
                        .orderByDesc(UserDO::getId));

      List<UserDTO> userDTOList=  userDOList.stream().map(userDO ->  {
            UserDTO userDTO = new UserDTO();
            userDTO.setUserId(userDO.getId());
            userDTO.setUserName(userDO.getUserName());
            userDTO.setEmail(userDO.getEmail());
            userDTO.setPhoneNumber(userDO.getPhoneNumber().getValue());
            userDTO.setIdentity(UserIdentityEnum.fromName(userDO.getIdentity()));
            return userDTO;
        }).collect(Collectors.toList());
      return userDTOList;
    }

    private UserLoginDTO loginByShortMessage(ShortMessageLoginParam loginParam) {
        String loginMobile = loginParam.getLoginMobile();
        String verificationCode = loginParam.getVerificationCode();

        if (!RegexUtil.checkMobile(loginMobile)) {
            throw new ServiceException(ServiceErrorCodeConstants.PHONE_NUMBER_ERROR);
        }
//获取用户数据：手机号在库里是 AES 密文，先加密成密文串再按字符串比较，不依赖 typeHandler 是否被全局注册
        UserDO userDO = userMapper.selectOne(
                Wrappers.<UserDO>lambdaQuery()
                        .eq(UserDO::getPhoneNumber, EncryptTypeHandler.encryptHex(loginMobile)));
        if (null == userDO) {
            throw new ServiceException(ServiceErrorCodeConstants.USER_NOT_EXIST);
        }
        //先把身份解析出来，避免 identity 值异常时后面 name() 抛 NPE
        UserIdentityEnum identity = UserIdentityEnum.fromName(userDO.getIdentity());
        if (null == identity) {
            throw new ServiceException(ServiceErrorCodeConstants.IDENTITY_ERROR);
        }
        if (StringUtils.hasText(loginParam.getMandatoryIdentity())
                && !loginParam.getMandatoryIdentity().equalsIgnoreCase(userDO.getIdentity())) {
            throw new ServiceException(ServiceErrorCodeConstants.IDENTITY_ERROR);
        }
//校验验证码
        String code = verificationCodeService.getVerificationCode(loginMobile);
        if (!StringUtils.hasText(code) || !code.equals(verificationCode)) {
            throw new ServiceException(ServiceErrorCodeConstants.VERIFICATION_CODE_ERROR);
        }

        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userDO.getId());
        claims.put("identity", identity.name());
        String token = JWTUtil.genJwt(claims);

        UserLoginDTO userLoginDTO = new UserLoginDTO();
        userLoginDTO.setToken(token);
        userLoginDTO.setIdentity(identity);
        return userLoginDTO;
    }

    private UserLoginDTO loginByPassword(UserPasswordLoginParam loginParam) {
        String loginName = loginParam.getLoginName();
        String password=loginParam.getPassword();
        UserDO userDO=null;
        if (!StringUtils.hasText(password)) {
            throw new ServiceException(ServiceErrorCodeConstants.PASSWORD_ERROR);
        }
        //根据邮箱获取用户信息
        if(RegexUtil.checkMail(loginName)){
            userDO = userMapper.selectOne(
                    Wrappers.<UserDO>lambdaQuery()
                            .eq(UserDO::getEmail, loginName));
        } else if (RegexUtil.checkMobile(loginName)) {
            //根据电话号码获取用户信息（库中为 AES 密文，先加密成密文串再比较，不依赖 typeHandler 全局注册）
            userDO = userMapper.selectOne(
                    Wrappers.<UserDO>lambdaQuery()
                            .eq(UserDO::getPhoneNumber, EncryptTypeHandler.encryptHex(loginName)));
        }else{
            throw new ServiceException(ServiceErrorCodeConstants.LOGIN_NOT_EXIST);
        }

        if(userDO==null){
            throw new ServiceException(ServiceErrorCodeConstants.USER_NOT_EXIST);
        }
        //先把身份解析出来，避免 identity 值异常时后面 name() 抛 NPE
        UserIdentityEnum identity = UserIdentityEnum.fromName(userDO.getIdentity());
        if (null == identity) {
            throw new ServiceException(ServiceErrorCodeConstants.IDENTITY_ERROR);
        }
        if (StringUtils.hasText(loginParam.getMandatoryIdentity()) &&
                !loginParam.getMandatoryIdentity().equalsIgnoreCase(userDO.getIdentity())) {
            //存在强制身份登录，但身份不同
            throw new ServiceException(ServiceErrorCodeConstants.IDENTITY_ERROR);
        }
        //普通用户注册时没有密码，库里是 NULL，这里必须先判空再比对，否则会 NPE
        String storedPassword = userDO.getPassword();
        if (!StringUtils.hasText(storedPassword) || !storedPassword.equals(DigestUtils.sha256Hex(password))) {
            throw new ServiceException(ServiceErrorCodeConstants.PASSWORD_ERROR);
        }
        Map<String,Object> claims=new HashMap<>();
        claims.put("userId",userDO.getId());
        claims.put("identity",identity.name());
        //获取用户信息且密码正确，返回token
        String token= JWTUtil.genJwt(claims);

        UserLoginDTO userLoginDTO=new UserLoginDTO();
        userLoginDTO.setToken(token);
        userLoginDTO.setIdentity(identity);
        return userLoginDTO;
    }

    private void checkRegisterInfo(UserRegisterParam param) {
        checkRegisterInfo(param, false);
    }

    private void checkRegisterInfo(UserRegisterParam param, boolean skipVerificationCode) {
        if (param == null) {
            throw new ServiceException(ServiceErrorCodeConstants.REGISTER_INFO_EMPTY);
        }
        //校验邮箱（checkMail 返回 true 表示格式合法）
        if (!RegexUtil.checkMail(param.getMail())) {
            throw new ServiceException(ServiceErrorCodeConstants.MAIL_ERROR);
        }

        //校验手机号
        if (!RegexUtil.checkMobile(param.getPhoneNumber())) {
            throw new ServiceException(ServiceErrorCodeConstants.PHONE_NUMBER_ERROR);
        }

        //校验身份
        if (null == UserIdentityEnum.fromName(param.getIdentity())) {
            throw new ServiceException(ServiceErrorCodeConstants.IDENTITY_ERROR);
        }

        //校验管理员密码必填
        if (param.getIdentity().equalsIgnoreCase(UserIdentityEnum.ADMIN.name())
                && !StringUtils.hasText(param.getPassword())) {
            throw new ServiceException(ServiceErrorCodeConstants.PASSWORD_IS_EMPTY);
        }

        //密码校验大于六位
        if (StringUtils.hasText(param.getPassword()) && !RegexUtil.checkPassword(param.getPassword())) {
            throw new ServiceException(ServiceErrorCodeConstants.PASSWORD_ERROR);
        }

        //邮箱是否唯一
        if (checkMailUsed(param.getMail())) {
            throw new ServiceException(ServiceErrorCodeConstants.MAIL_USED);
        }

        //手机号是否唯一
        if (checkPhoneNumberUsed(param.getPhoneNumber())) {
            throw new ServiceException(ServiceErrorCodeConstants.PHONE_NUMBER_USED);
        }

        //普通用户自助注册必须校验短信验证码
        //（管理员在后台建号时由 controller 传入 skipVerificationCode=true，跳过这一步）
        //放在最后：手机号都已被占用时，没必要让用户先去收验证码
        if (!skipVerificationCode) {
            String code = verificationCodeService.getVerificationCode(param.getPhoneNumber());
            if (!StringUtils.hasText(code) || !code.equals(param.getVerificationCode())) {
                throw new ServiceException(ServiceErrorCodeConstants.VERIFICATION_CODE_ERROR);
            }
        }
    }

    /**
     * 邮箱是否已被注册
     *
     * @param mail 邮箱
     * @return true 表示已存在（不可用）
     */
    private boolean checkMailUsed(String mail) {
        if (!StringUtils.hasText(mail)) return false;
        return userMapper.selectCount(
                Wrappers.<UserDO>lambdaQuery().eq(UserDO::getEmail, mail)) > 0;
    }

    /**
     * 手机号是否已被注册
     *
     * @param phoneNumber 手机号
     * @return true 表示已存在（不可用）
     */
    private boolean checkPhoneNumberUsed(String phoneNumber) {
        if (!StringUtils.hasText(phoneNumber)) return false;
        //同样用密文串比较，避免查重因为 typeHandler 没生效而永远返回 false
        return userMapper.selectCount(
                Wrappers.<UserDO>lambdaQuery()
                        .eq(UserDO::getPhoneNumber, EncryptTypeHandler.encryptHex(phoneNumber))) > 0;
    }
}

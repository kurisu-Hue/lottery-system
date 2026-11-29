package org.example.lotterysystem.service.Impl;

import org.example.lotterysystem.common.Util.*;
import org.example.lotterysystem.common.errorcode.ServiceErrorCodeConstants;
import org.example.lotterysystem.common.exceotion.ServiceException;
import org.example.lotterysystem.service.VerificationCodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class VerificationCodeServiceImpl implements VerificationCodeService {
    @Autowired
    private SMSUtil smsUtil;
    @Autowired
    private RedisUtil redisUtil;
    //为了区分业务，一个给key加上前缀
    private static final String VERIFICATION_CODE_PREFIX="VERIFICATION_CODE_";
    private static final Long VERIFICATION_CODE_TIME = 60L;
    private static final String VERIFICATION_CODE_TEMPLATE_CODE="100001";
    @Override
    public void sendVerificationCode(String phoneNumber) {
        //校验手机号
        if(!RegexUtil.checkMobile(phoneNumber)){
            throw new ServiceException(ServiceErrorCodeConstants.PHONE_NUMBER_ERROR);
        }

        //生成随机验证码
        String code= CaptchaUtil.getCaptcha(4);

        //发送验证码
        //模板内容是：您的验证码为${code}。...以上验证码${min}分钟内有效...
        //两个占位符都必须传，少一个就会报 isv.INVALID_PARAMETERS：模版变量xxx内容非法
        Map<String,String> map = new HashMap<>();
        map.put("code",code);
        //分钟数按 Redis 的过期时间算，保证短信文案和实际有效期一致
        map.put("min", String.valueOf(VERIFICATION_CODE_TIME / 60));
        smsUtil.sendMessage(VERIFICATION_CODE_TEMPLATE_CODE,phoneNumber, JacksonUtil.writeValueAsString(map));

        //缓存验证码
        redisUtil.set(VERIFICATION_CODE_PREFIX+phoneNumber,code,VERIFICATION_CODE_TIME);

        //

    }

    @Override
    public String getVerificationCode(String phoneNumber) {
        return redisUtil.get(VERIFICATION_CODE_PREFIX+phoneNumber);
    }
}

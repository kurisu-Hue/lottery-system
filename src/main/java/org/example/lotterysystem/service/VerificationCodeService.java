package org.example.lotterysystem.service;

import lombok.Data;

//短信验证码服务

public interface VerificationCodeService {
    //发送验证码
    void sendVerificationCode(String phoneNumber);
//从缓存中获取验证码
    String getVerificationCode(String phoneNumber);
}

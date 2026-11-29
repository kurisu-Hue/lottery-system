package org.example.lotterysystem.controller.result;

import lombok.Data;

@Data
public class UserLoginResult {
    /**
     * JWT令牌
     */
    String token;
    /**
     * 用户身份信息
     */
    String identity;
}

package org.example.lotterysystem.service.dto;

import lombok.Data;
import org.example.lotterysystem.service.enums.UserIdentityEnum;

@Data
public class UserLoginDTO {
    /**
     * JWT令牌
     */
    private String token;
    /**
     * 用户身份信息
     */
    private UserIdentityEnum identity;
}

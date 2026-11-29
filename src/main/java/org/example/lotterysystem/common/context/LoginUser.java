package org.example.lotterysystem.common.context;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.example.lotterysystem.service.enums.UserIdentityEnum;

/**
 * 当前登录用户（从 JWT 里解析出来）
 */
@Data
@AllArgsConstructor
public class LoginUser {

    private Long userId;

    private UserIdentityEnum identity;

    public boolean isAdmin() {
        return identity == UserIdentityEnum.ADMIN;
    }
}

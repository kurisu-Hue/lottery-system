package org.example.lotterysystem.controller.param;

import lombok.Data;

import java.io.Serializable;

@Data
public class UserLoginParam  implements Serializable {
    /**
     * 是否强制某身份登录
     */
    String mandatoryIdentity;

}

package org.example.lotterysystem.service.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;
import org.example.lotterysystem.dao.dataobject.Encrypt;
import org.example.lotterysystem.dao.handler.EncryptTypeHandler;
import org.example.lotterysystem.service.enums.UserIdentityEnum;

@Data
public class UserDTO {
    private Long userId;
    private String userName;

    private String email;


    @TableField(typeHandler = EncryptTypeHandler.class)
    private String phoneNumber;


    private UserIdentityEnum identity;
}

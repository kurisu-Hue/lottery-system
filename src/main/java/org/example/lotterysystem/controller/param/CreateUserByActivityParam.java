package org.example.lotterysystem.controller.param;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

@Data
public  class CreateUserByActivityParam implements Serializable {
    /**
     * 人员id
     */
    @NotNull
    Long userId;
    /**
     * 人员名字
     */
    @NotNull
    String userName;
}

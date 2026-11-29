package org.example.lotterysystem.controller.param;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

/**
 * 普通用户报名活动的入参
 */
@Data
public class EnrollActivityParam implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 要报名的活动id
     */
    @NotNull(message = "活动id不能为空")
    private Long activityId;
}

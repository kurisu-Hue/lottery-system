package org.example.lotterysystem.controller.param;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

/**
 * 管理员审核报名的入参
 */
@Data
public class ReviewEnrollmentParam implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 报名记录id
     */
    @NotNull(message = "报名记录id不能为空")
    private Long enrollmentId;

    /**
     * true 同意 / false 拒绝
     */
    @NotNull(message = "审核结果不能为空")
    private Boolean approve;

    /**
     * 审核备注，选填
     */
    private String remark;
}

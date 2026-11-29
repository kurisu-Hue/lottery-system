package org.example.lotterysystem.controller.result;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 管理员审核页的报名列表项
 */
@Data
public class EnrollmentInfoResult implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long enrollmentId;

    private Long activityId;

    private String activityName;

    private Long userId;

    private String userName;

    /** PENDING / APPROVED / REJECTED */
    private String status;

    /** 待审核 / 已通过 / 已拒绝 */
    private String statusName;

    /** 审核备注 */
    private String remark;

    private Date enrollTime;
}

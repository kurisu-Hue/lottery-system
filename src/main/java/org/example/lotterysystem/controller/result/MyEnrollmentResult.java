package org.example.lotterysystem.controller.result;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 用户端「我的报名」列表项
 */
@Data
public class MyEnrollmentResult implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long activityId;

    private String activityName;

    /** 状态码：PENDING / APPROVED / REJECTED */
    private String status;

    /** 状态中文：待审核 / 已通过 / 已拒绝 */
    private String statusName;

    /** 报名时间 */
    private Date enrollTime;
}

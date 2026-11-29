package org.example.lotterysystem.service.dto;

import lombok.Data;
import org.example.lotterysystem.service.enums.EnrollmentStatusEnum;

import java.util.Date;

/**
 * 报名记录（service 层返回给 controller 用）
 * <p>
 * 用户端「我的报名」和管理员「报名审核列表」共用
 */
@Data
public class EnrollmentDTO {

    /** 报名记录id（管理员审核时要用） */
    private Long enrollmentId;

    private Long activityId;

    private String activityName;

    /** 报名人id */
    private Long userId;

    /** 报名人姓名 */
    private String userName;

    /** 报名状态 */
    private EnrollmentStatusEnum status;

    /** 审核备注 */
    private String remark;

    /** 报名时间 */
    private Date enrollTime;
}

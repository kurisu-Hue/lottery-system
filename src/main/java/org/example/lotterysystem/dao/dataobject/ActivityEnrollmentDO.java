package org.example.lotterysystem.dao.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 对应 activity_enrollment 表：普通用户对公开制活动的报名记录
 * <p>
 * 必须显式声明 @TableName，父类 BaseDO 上挂的是 "`user`"
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("activity_enrollment")
public class ActivityEnrollmentDO extends BaseDO {

    /** 活动id */
    private Long activityId;

    /** 报名用户id */
    private Long userId;

    /** 报名用户名称（冗余，便于列表直接展示） */
    private String userName;

    /** 报名状态：PENDING / APPROVED / REJECTED */
    private String status;

    /** 审核备注 */
    private String remark;
}

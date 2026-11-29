package org.example.lotterysystem.controller.param;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class CreateActivityParam {
    /**
     * 抽奖活动名称
     */
    @NotBlank(message = "活动名字不能为空")
    String activityName;
    /**
     * 活动描述
     */
    @NotBlank(message = "活动描述不能为空")
    String description;
    /**
     * 奖品列表
     */
    @NotEmpty(message = "活动关联奖品不能为空")
            @Valid
    List<CreatePrizeByActivityParam> activityPrizeList;
    /**
     * 参与方式：INVITE 邀请制 / PUBLIC 公开制
     * <p>
     * 不传时按邀请制处理，兼容旧版前端
     */
    private String joinType;
    /**
     * 参加人员列表
     * <p>
     * 邀请制必须勾选（在 service 层按 joinType 校验）；
     * 公开制可以为空，由普通用户自己报名
     */
            @Valid
    List<CreateUserByActivityParam> activityUserList;
}

package org.example.lotterysystem.dao.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper=true)
@TableName("activity")
public class ActivityDO extends BaseDO {

    private String activityName;

    private String description;

    private String status;

    /**
     * 参与方式：INVITE 邀请制 / PUBLIC 公开制
     * 库里默认 INVITE，历史数据行为不变
     */
    private String joinType;
}

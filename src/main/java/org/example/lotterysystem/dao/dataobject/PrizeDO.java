package org.example.lotterysystem.dao.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 对应数据库 prize 表
 * <p>
 * 必须显式声明表名：父类 BaseDO 上的 @TableName 是 "`user`"，
 * 子类不写就会继承成查/写 user 表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("prize")
public class PrizeDO extends BaseDO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 奖品名字
     */
    private String name;
    /**
     * 图片索引
     */

    private String imageUrl;
    /**
     * 价格
     */
    private BigDecimal price;
    /**
     * 描述
     */
    private String description;
}

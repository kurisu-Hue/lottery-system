package org.example.lotterysystem.dao.dataobject;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 所有 DO 的公共父类
 * <p>
 * MyBatis-Plus 实体注册时会扫描父类，父类上带 @TableName 即以此为表名，
 * 子类（如 UserDO）会继承该表名，可不再重复声明
 */
@Data
@TableName("`user`")
public class BaseDO implements Serializable {

    private static final long serialVersionUID = 1L;

    //主键，自增；指定 AUTO 后 insert 完会把自增 id 回填到对象里
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    //创建时间
    private Date gmtCreate;

    //更新时间
    private Date gmtModified;
}

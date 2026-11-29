package org.example.lotterysystem.dao.dataobject;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.example.lotterysystem.dao.handler.EncryptTypeHandler;

/**
 * 对应数据库 user 表
 * <p>
 * autoResultMap = true 必须加：查询时 MyBatis 用的是自动生成的 resultMap，
 * 不开这个开关 @TableField(typeHandler = ...) 只在写库时生效，读库不会解密
 */
@Data
//带上父类属性
@EqualsAndHashCode(callSuper = true)
@TableName(value = "`user`", autoResultMap = true)
public class UserDO extends BaseDO {


    private String userName;

    private String email;

    //处理的时候会用aes进行加密，显式指定 typeHandler，不依赖全局扫描
    @TableField(typeHandler = EncryptTypeHandler.class)
    private Encrypt phoneNumber;

    private String password;

    private String identity;
}

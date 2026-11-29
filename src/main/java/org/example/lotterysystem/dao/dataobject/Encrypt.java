package org.example.lotterysystem.dao.dataobject;

import lombok.Data;

import java.io.Serializable;

/**
 * 加密字段的包装类
 * <p>
 * 必须实现 Serializable：MyBatis 在条件构造器里（如 selectCount 的 eq 参数）
 * 会用 ObjectTypeHandler 处理该参数，ObjectTypeHandler 内部走 setObject，
 * 驱动层会对参数做序列化检测，不可序列化会直接抛 NotSerializableException
 */
@Data
public class Encrypt implements Serializable {

    private static final long serialVersionUID = 1L;

    private String value;

    public Encrypt() {
    }

    public Encrypt(String value) {
        this.value = value;
    }
}

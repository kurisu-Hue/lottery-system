package org.example.lotterysystem.dao.handler;

import cn.hutool.crypto.SecureUtil;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedJdbcTypes;
import org.apache.ibatis.type.MappedTypes;
import org.example.lotterysystem.dao.dataobject.Encrypt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * 手机号等敏感字段的加解密处理器（AES/ECB 确定性加密）
 * <p>
 * 密钥通过配置项 encrypt.aes-key 注入。注意：默认值必须与库中已有密文匹配，
 * 否则历史数据会解密失败（BadPaddingException）。真要换密钥，得先把所有密文用旧密钥解密、
 * 再用新密钥重新加密写回，不能只改配置。
 */
@Component
@MappedTypes(Encrypt.class)
// includeNullJdbcType = true：JdbcType 为空时也能匹配到这个 handler，否则部分场景匹配不上
@MappedJdbcTypes(value = {JdbcType.VARCHAR}, includeNullJdbcType = true)
public class EncryptTypeHandler extends BaseTypeHandler<Encrypt> {

    private static final Logger logger = LoggerFactory.getLogger(EncryptTypeHandler.class);

    /**
     * 默认密钥：与历史密文匹配，改动前请先迁移数据
     */
    private static final String DEFAULT_AES_KEY = "123456789abcdefg";

    private static volatile byte[] aesKey = DEFAULT_AES_KEY.getBytes(StandardCharsets.UTF_8);

    @Value("${encrypt.aes-key:}")
    public void setAesKey(String key) {
        if (!StringUtils.hasText(key)) {
            return;
        }
        byte[] bytes = key.getBytes(StandardCharsets.UTF_8);
        if (bytes.length != 16 && bytes.length != 24 && bytes.length != 32) {
            throw new IllegalStateException(
                    "encrypt.aes-key 长度必须是 16 / 24 / 32 字节，当前 " + bytes.length + " 字节");
        }
        if (!DEFAULT_AES_KEY.equals(key)) {
            logger.warn("使用自定义 encrypt.aes-key，库中已有的密文将无法解密，除非已用新密钥重新加密");
        }
        aesKey = bytes;
    }

    /**
     * 把明文加密成与库中一致的密文（AES/ECB 确定性加密，同明文必得同密文）
     * <p>
     * 查询条件请用这个方法拿到密文串再 eq，这样不依赖 typeHandler 是否被全局注册，
     * 比 eq(字段, new Encrypt(x)) 更稳
     */
    public static String encryptHex(String plainText) {
        if (!StringUtils.hasText(plainText)) {
            return null;
        }
        return SecureUtil.aes(aesKey).encryptHex(plainText);
    }

    @Override
    //sql预编译对象     需要赋值的索引位置  原本i需要赋的值    jdbc类型
    public void setNonNullParameter(PreparedStatement ps, int i, Encrypt parameter, JdbcType jdbcType) throws SQLException {
        if (parameter == null || parameter.getValue() == null) {
            ps.setString(i, null);
            return;
        }
        ps.setString(i, encryptHex(parameter.getValue()));
    }

    @Override
    //结果集           //索引名
    public Encrypt getNullableResult(ResultSet rs, String columnName) throws SQLException {
        return decrypt(rs.getString(columnName));
    }

    @Override
    public Encrypt getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        return decrypt(rs.getString(columnIndex));
    }

    @Override
    //结果集           索引
    public Encrypt getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        return decrypt(cs.getString(columnIndex));
    }

    //解密
    private Encrypt decrypt(String str) {
        if (!StringUtils.hasText(str)) {
            return null;
        }
        return new Encrypt(SecureUtil.aes(aesKey).decryptStr(str));
    }
}

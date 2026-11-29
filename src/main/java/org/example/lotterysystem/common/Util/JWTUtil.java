package org.example.lotterysystem.common.Util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtParserBuilder;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT 工具类
 * <p>
 * 签名密钥通过配置项 jwt.secret 注入（至少 32 字节）。
 * 之所以不复用硬编码常量：本仓库是公开的，密钥一旦写死在代码里，
 * 任何人都能用它签出 identity=ADMIN 的令牌直接调用后台接口。
 */
@Component
public class JWTUtil {
    private static final Logger logger = LoggerFactory.getLogger(JWTUtil.class);

    /**
     * 内置默认密钥：只为了本地 clone 下来能直接跑起来。
     * 生产环境必须在配置里设置 jwt.secret，否则这个默认值人尽皆知，等于没有签名保护。
     */
    private static final String DEFAULT_SECRET = "lottery-system-default-demo-secret-please-change";

    /**
     * 签名密钥，由 {@link #setSecret(String)} 在 Spring 启动时覆盖
     */
    private static volatile SecretKey secretKey = buildKey(DEFAULT_SECRET);

    /**
     * 过期时间(单位: 毫秒)
     */
    private static final long EXPIRATION = 60 * 60 * 1000;

    private static SecretKey buildKey(String secret) {
        byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) {
            throw new IllegalArgumentException("JWT 密钥长度不足：至少需要 32 字节，当前 " + bytes.length + " 字节");
        }
        return Keys.hmacShaKeyFor(bytes);
    }

    @Value("${jwt.secret:}")
    public void setSecret(String secret) {
        if (!StringUtils.hasText(secret)) {
            logger.warn("未配置 jwt.secret，正在使用内置默认密钥，请勿用于生产环境！"
                    + "生成方式：openssl rand -hex 32");
            return;
        }
        try {
            secretKey = buildKey(secret);
            logger.info("已加载自定义 jwt.secret");
        } catch (Exception e) {
            throw new IllegalStateException(
                    "jwt.secret 配置不合法，要求至少 32 字节，可用 openssl rand -hex 32 生成", e);
        }
    }

    /**
     * 生成令牌
     */
    public static String genJwt(Map<String, Object> claim) {
        return Jwts.builder()
                .setClaims(claim)             // 自定义内容(载荷)
                .setIssuedAt(new Date())      // 设置签发时间
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION)) // 设置过期时间
                .signWith(secretKey)          // 签名算法
                .compact();
    }

    /**
     * 解析并验签
     */
    public static Claims parseJWT(String jwt) {
        if (!StringUtils.hasLength(jwt)) {
            return null;
        }
        // 创建解析器, 设置签名密钥
        JwtParserBuilder jwtParserBuilder = Jwts.parserBuilder().setSigningKey(secretKey);
        Claims claims = null;
        try {
            claims = jwtParserBuilder.build().parseClaimsJws(jwt).getBody();
        } catch (Exception e) {
            // 签名验证失败
            logger.error("解析令牌错误,jwt:{}", jwt, e);
        }
        return claims;
    }

    /**
     * 从token中获取用户ID
     */
    public static Long getUserIdFromToken(String jwtToken) {
        Claims claims = JWTUtil.parseJWT(jwtToken);
        if (claims != null) {
            Map<String, Object> userInfo = new HashMap<>(claims);
            Object userId = userInfo.get("userId");
            // JSON 反序列化后小数字会变成 Integer，直接强转 Long 会 ClassCastException
            return userId instanceof Number ? ((Number) userId).longValue() : null;
        }
        return null;
    }
}

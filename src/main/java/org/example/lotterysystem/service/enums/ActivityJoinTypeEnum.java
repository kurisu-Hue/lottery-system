package org.example.lotterysystem.service.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 活动的参与方式
 * <p>
 * INVITE：邀请制，管理员创建时圈定人员，只有被圈定的人能参与
 * PUBLIC：公开制，普通用户登录后可以自己报名，管理员审核通过后加入参与名单
 */
@Getter
@AllArgsConstructor
public enum ActivityJoinTypeEnum {

    INVITE("邀请制"),

    PUBLIC("公开制");

    private final String message;

    /**
     * 找不到时返回 null，调用方必须判空（和 ActivityPrizeTiersEnum 保持一致）
     */
    public static ActivityJoinTypeEnum fromName(String name) {
        if (name == null) {
            return null;
        }
        for (ActivityJoinTypeEnum e : ActivityJoinTypeEnum.values()) {
            if (e.name().equalsIgnoreCase(name)) {
                return e;
            }
        }
        return null;
    }

    public boolean isPublic() {
        return this == PUBLIC;
    }
}

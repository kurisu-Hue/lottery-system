package org.example.lotterysystem.service.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 活动报名状态
 * <p>
 * PENDING  待审核：用户刚报名，等管理员处理
 * APPROVED 已通过：管理员同意，写入活动参与名单（activity_user）
 * REJECTED 已拒绝：管理员拒绝，不参与抽奖
 */
@Getter
@AllArgsConstructor
public enum EnrollmentStatusEnum {

    PENDING("待审核"),

    APPROVED("已通过"),

    REJECTED("已拒绝");

    private final String message;

    /**
     * 找不到时返回 null，调用方必须判空
     */
    public static EnrollmentStatusEnum fromName(String name) {
        if (name == null) {
            return null;
        }
        for (EnrollmentStatusEnum e : EnrollmentStatusEnum.values()) {
            if (e.name().equalsIgnoreCase(name)) {
                return e;
            }
        }
        return null;
    }
}

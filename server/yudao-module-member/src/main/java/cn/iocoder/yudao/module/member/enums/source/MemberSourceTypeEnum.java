package cn.iocoder.yudao.module.member.enums.source;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 客户来源类型枚举（PRD B01）
 */
@Getter
@AllArgsConstructor
public enum MemberSourceTypeEnum {

    PERSONAL_SHARE(1, "个人微信分享"),
    OFFLINE_EVENT(2, "线下活动"),
    WECOM_OLD(3, "企微老客"),
    GIFT(4, "礼赠收礼"),
    PARTNER(5, "团长/合作渠道"),
    NATURAL(6, "自然流量"),
    OTHER(7, "其他");

    private final Integer type;
    private final String name;

    public static MemberSourceTypeEnum valueOf(Integer type) {
        for (MemberSourceTypeEnum value : values()) {
            if (value.getType().equals(type)) {
                return value;
            }
        }
        return null;
    }

}

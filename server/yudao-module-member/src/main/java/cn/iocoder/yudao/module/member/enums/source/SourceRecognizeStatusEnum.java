package cn.iocoder.yudao.module.member.enums.source;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 会员来源识别状态枚举（V2 FR-021）
 */
@Getter
@AllArgsConstructor
public enum SourceRecognizeStatusEnum {

    RECOGNIZED("RECOGNIZED", "已识别"),
    UNKNOWN_MISSING("UNKNOWN_MISSING", "无法识别-未携带来源"),
    UNKNOWN_INVALID("UNKNOWN_INVALID", "无法识别-来源编码无效"),
    UNKNOWN_DISABLED("UNKNOWN_DISABLED", "无法识别-来源已停用或过期");

    private final String code;
    private final String label;

}

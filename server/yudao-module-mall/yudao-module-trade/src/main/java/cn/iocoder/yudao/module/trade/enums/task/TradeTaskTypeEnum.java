package cn.iocoder.yudao.module.trade.enums.task;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 任务类型枚举
 */
@Getter
@AllArgsConstructor
public enum TradeTaskTypeEnum {

    NEW_MEMBER(1, "新人注册"),
    PROFILE(2, "资料完善"),
    FIRST_ORDER(3, "首单"),
    REPURCHASE(4, "复购"),
    PROFILE_QUESTION(5, "画像完善");

    private final Integer type;
    private final String name;

}

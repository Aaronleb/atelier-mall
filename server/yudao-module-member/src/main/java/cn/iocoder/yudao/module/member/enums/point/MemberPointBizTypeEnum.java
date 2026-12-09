package cn.iocoder.yudao.module.member.enums.point;

import cn.hutool.core.util.EnumUtil;
import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Objects;

/**
 * 会员积分的业务类型枚举
 *
 * @author 芋道源码
 */
@AllArgsConstructor
@Getter
public enum MemberPointBizTypeEnum implements ArrayValuable<Integer> {

    SIGN(1, "签到", "签到获得 {} 积分", true),
    ADMIN(2, "管理员修改", "管理员修改 {} 积分", true),

    ORDER_USE(11, "订单积分抵扣", "下单使用 {} 积分", false), // 下单时，扣减积分
    ORDER_USE_CANCEL(12, "订单积分抵扣（整单取消）", "订单取消，退还 {} 积分", true), // ORDER_USE 的取消
    ORDER_USE_CANCEL_ITEM(13, "订单积分抵扣（单个退款）", "订单退款，退还 {} 积分", true), // ORDER_USE 的取消
    ORDER_USE_PARTIAL_REFUND_RETURN(14, "订单积分抵扣（部分退款退回）", "部分退款，退还 {} 积分", true),

    ORDER_GIVE(21, "订单积分奖励", "下单获得 {} 积分", true), // 支付订单时，赠送积分
    ORDER_GIVE_CANCEL(22, "订单积分奖励（整单取消）", "订单取消，退还 {} 积分", false), // ORDER_GIVE 的取消
    ORDER_GIVE_CANCEL_ITEM(23, "订单积分奖励（单个退款）", "订单退款，扣除赠送的 {} 积分", false), // ORDER_GIVE 的取消
    ORDER_GIVE_PARTIAL_REFUND_DEDUCT(24, "订单积分奖励（部分退款扣回）", "部分退款，扣回赠送的 {} 积分", false),

    // V2 扩展业务类型（Wave 0 冻结）
    GIFT_GIVE(31, "礼赠积分奖励", "社交送礼获得 {} 积分", true),
    GIFT_GIVE_CANCEL(32, "礼赠积分扣回", "礼赠取消/退款，扣回 {} 积分", false),
    REFERRAL_FIRST_ORDER(41, "普通推荐首购奖励", "推荐新客完成有效首购获得 {} 积分", true),
    REFERRAL_FIRST_ORDER_CANCEL(42, "普通推荐首购扣回", "被推荐订单取消/退款，扣回 {} 积分", false),
    TASK_REWARD(51, "行为任务积分奖励", "完成指定行为获得 {} 积分", true),
    ADMIN_MANUAL_DEDUCT(52, "管理员人工扣减", "管理员人工扣减 {} 积分", false)
    ;

    /**
     * 类型
     */
    private final Integer type;
    /**
     * 名字
     */
    private final String name;
    /**
     * 描述
     */
    private final String description;
    /**
     * 是否为扣减积分
     */
    private final boolean add;

    @Override
    public Integer[] array() {
        return new Integer[0];
    }

    public static MemberPointBizTypeEnum getByType(Integer type) {
        return EnumUtil.getBy(MemberPointBizTypeEnum.class,
                e -> Objects.equals(type, e.getType()));
    }

}

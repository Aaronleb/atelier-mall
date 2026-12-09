package cn.iocoder.yudao.module.trade.service.price.calculator;

import cn.hutool.core.util.BooleanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.module.member.api.config.MemberConfigApi;
import cn.iocoder.yudao.module.member.api.config.dto.MemberConfigRespDTO;
import cn.iocoder.yudao.module.member.api.user.MemberUserApi;
import cn.iocoder.yudao.module.member.api.user.dto.MemberUserRespDTO;
import cn.iocoder.yudao.module.member.service.ruleconfig.MallRuleConfigService;
import cn.iocoder.yudao.module.promotion.enums.common.PromotionTypeEnum;
import cn.iocoder.yudao.module.trade.enums.order.TradeOrderTypeEnum;
import cn.iocoder.yudao.module.trade.service.price.bo.TradePriceCalculateReqBO;
import cn.iocoder.yudao.module.trade.service.price.bo.TradePriceCalculateRespBO;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.filterList;

/**
 * 使用积分的 {@link TradePriceCalculator} 实现类（V2 · FR-041）
 * <p>
 * 从 Wave 0 规则配置中心读取 {@code oq008.point.deduct_rate}：
 * <ul>
 *     <li>严格按 1 积分 = 0.1 元（10 分）、100 积分 = 10 元计算</li>
 *     <li>默认不强制抵扣，仅当会员主动勾选 {@code pointStatus=true} 时生效</li>
 *     <li>校验最低使用门槛、单笔最大抵扣比例/上限与实付严格大于 0（不为负）</li>
 * </ul>
 *
 * @author owen
 */
@Component
@Order(TradePriceCalculator.ORDER_POINT_USE)
@Slf4j
public class TradePointUsePriceCalculator implements TradePriceCalculator {

    private static final String RULE_KEY_DEDUCT_RATE = "oq008.point.deduct_rate";
    private static final int DEFAULT_POINT_TO_CENT = 10; // 1 积分 = 0.1 元 = 10 分
    private static final int DEFAULT_MIN_USE_POINT = 10;
    private static final int DEFAULT_MAX_DEDUCT_PERCENT = 50;

    @Resource
    private MemberConfigApi memberConfigApi;
    @Resource
    private MemberUserApi memberUserApi;
    @Autowired(required = false)
    private MallRuleConfigService mallRuleConfigService;

    @Override
    public void calculate(TradePriceCalculateReqBO param, TradePriceCalculateRespBO result) {
        // 判断订单类型是否不为积分商城活动
        if (ObjectUtil.equal(result.getType(), TradeOrderTypeEnum.POINT.getType())) {
            return;
        }
        // 0. 初始化积分（始终以最新账户余额为准）
        MemberUserRespDTO user = memberUserApi.getUser(param.getUserId());
        int availablePoint = user != null && user.getPoint() != null ? Math.max(0, user.getPoint()) : 0;
        result.setTotalPoint(availablePoint).setUsePoint(0);

        // 1.1 校验会员是否主动勾选使用积分（FR-041：默认不强制抵扣）
        if (!BooleanUtil.isTrue(param.getPointStatus())) {
            return;
        }
        // 1.2 安全拦截：oq008 规则行存在但未经甲方冻结确认时，不提供积分抵扣（不改变订单应付金额）
        if (mallRuleConfigService != null && mallRuleConfigService.getByKey(RULE_KEY_DEDUCT_RATE) != null
                && !mallRuleConfigService.isFrozen(RULE_KEY_DEDUCT_RATE)) {
            log.info("[calculate][oq008 未冻结，积分抵扣待确认暂不生效 userId={}]", param.getUserId());
            return;
        }
        // 1.3 读取 V2 规则配置 oq008.point.deduct_rate（兼容旧 MemberConfig）
        Map<String, Object> ruleMap = mallRuleConfigService != null
                ? mallRuleConfigService.getRuleMap(RULE_KEY_DEDUCT_RATE)
                : Collections.emptyMap();
        MemberConfigRespDTO config = memberConfigApi.getConfig();
        if (ruleMap.isEmpty() && !isLegacyDeductPointEnable(config)) {
            return;
        }
        // 1.3 校验用户积分余额
        if (availablePoint <= 0) {
            return;
        }

        int pointToCent = resolveInt(ruleMap, "pointToCent",
                config != null && config.getPointTradeDeductUnitPrice() != null && config.getPointTradeDeductUnitPrice() > 0
                        ? config.getPointTradeDeductUnitPrice() : DEFAULT_POINT_TO_CENT);
        int minUsePoint = resolveInt(ruleMap, "minUsePoint", DEFAULT_MIN_USE_POINT);
        int maxDeductPercent = resolveInt(ruleMap, "maxDeductPercent", DEFAULT_MAX_DEDUCT_PERCENT);

        if (pointToCent <= 0 || availablePoint < minUsePoint) {
            log.info("[calculate][积分未达最低使用门槛] userId={} available={} minUsePoint={}",
                    param.getUserId(), availablePoint, minUsePoint);
            return;
        }

        // 2.1 计算本单最大允许抵扣金额（分）与实际使用积分
        int pointPrice = calculatePointPrice(config, pointToCent, minUsePoint, maxDeductPercent, availablePoint, result);
        if (pointPrice <= 0 || result.getUsePoint() == null || result.getUsePoint() <= 0) {
            result.setUsePoint(0);
            return;
        }

        // 2.2 计算分摊的积分、抵扣金额
        List<TradePriceCalculateRespBO.OrderItem> orderItems = filterList(result.getItems(), TradePriceCalculateRespBO.OrderItem::getSelected);
        List<Integer> dividePointPrices = TradePriceCalculatorHelper.dividePrice(orderItems, pointPrice);
        List<Integer> divideUsePoints = TradePriceCalculatorHelper.dividePrice(orderItems, result.getUsePoint());

        // 3.1 记录优惠明细
        TradePriceCalculatorHelper.addPromotion(result, orderItems,
                param.getUserId(), "积分抵扣", PromotionTypeEnum.POINT.getType(),
                StrUtil.format("积分抵扣：使用 {} 积分，省 {} 元", result.getUsePoint(), TradePriceCalculatorHelper.formatPrice(pointPrice)),
                dividePointPrices);
        // 3.2 更新 SKU 优惠金额
        for (int i = 0; i < orderItems.size(); i++) {
            TradePriceCalculateRespBO.OrderItem orderItem = orderItems.get(i);
            orderItem.setPointPrice(dividePointPrices.get(i));
            orderItem.setUsePoint(divideUsePoints.get(i));
            TradePriceCalculatorHelper.recountPayPrice(orderItem);
        }
        TradePriceCalculatorHelper.recountAllPrice(result);
    }

    private boolean isLegacyDeductPointEnable(MemberConfigRespDTO config) {
        return config != null
                && BooleanUtil.isTrue(config.getPointTradeDeductEnable())
                && config.getPointTradeDeductUnitPrice() != null
                && config.getPointTradeDeductUnitPrice() > 0;
    }

    private Integer calculatePointPrice(MemberConfigRespDTO config, int pointToCent, int minUsePoint,
                                        int maxDeductPercent, int availablePoint, TradePriceCalculateRespBO result) {
        int payPrice = result.getPrice() != null && result.getPrice().getPayPrice() != null
                ? result.getPrice().getPayPrice() : 0;
        // 至少保留 1 分钱实付，绝不允许抵扣至 0 元或负数实付
        int maxPayDeductCent = Math.max(0, payPrice - 1);
        if (maxPayDeductCent <= 0) {
            return 0;
        }

        // 按单笔最大抵扣比例约束上限
        int boundedPercent = Math.max(1, Math.min(100, maxDeductPercent));
        int maxPercentCent = (int) Math.floor(payPrice * (boundedPercent / 100.0));
        int maxAllowedCent = Math.min(maxPayDeductCent, maxPercentCent);

        // 向下取整反推本单最多可使用积分
        int maxAllowedPoint = maxAllowedCent / pointToCent;
        // 若旧版 MemberConfig 还设置了单笔积分上限，一并取最小值约束
        if (config != null && config.getPointTradeDeductMaxPrice() != null && config.getPointTradeDeductMaxPrice() > 0) {
            maxAllowedPoint = Math.min(maxAllowedPoint, config.getPointTradeDeductMaxPrice());
        }

        int usePoint = Math.min(availablePoint, maxAllowedPoint);
        if (usePoint < minUsePoint || usePoint <= 0) {
            return 0;
        }

        int pointPrice = usePoint * pointToCent;
        // 二次防线：确保抵扣金额严格小于应付金额
        if (pointPrice >= payPrice) {
            usePoint = (payPrice - 1) / pointToCent;
            if (usePoint < minUsePoint || usePoint <= 0) {
                return 0;
            }
            pointPrice = usePoint * pointToCent;
        }
        result.setUsePoint(usePoint);
        return pointPrice;
    }

    private int resolveInt(Map<String, Object> map, String key, int defaultVal) {
        if (map == null) {
            return defaultVal;
        }
        Object val = map.get(key);
        if (val instanceof Number) {
            return ((Number) val).intValue();
        }
        if (val != null) {
            try {
                return Integer.parseInt(String.valueOf(val));
            } catch (NumberFormatException ignored) {
                return defaultVal;
            }
        }
        return defaultVal;
    }

}

package cn.iocoder.yudao.module.promotion.service.couponshare;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.module.promotion.dal.dataobject.coupon.CouponShareDO;
import cn.iocoder.yudao.module.promotion.dal.dataobject.coupon.CouponTemplateDO;
import cn.iocoder.yudao.module.promotion.dal.mysql.coupon.CouponShareMapper;
import cn.iocoder.yudao.module.promotion.dal.mysql.coupon.CouponTemplateMapper;
import cn.iocoder.yudao.module.promotion.service.coupon.CouponService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception0;

/**
 * 优惠券分享领取 Service 实现类（A11）
 */
@Service
@Validated
@Slf4j
public class CouponShareServiceImpl implements CouponShareService {

    @Resource
    private CouponShareMapper couponShareMapper;
    @Resource
    private CouponTemplateMapper couponTemplateMapper;
    @Resource
    private CouponService couponService;

    @Override
    public Map<String, Object> createShare(Long userId, Long templateId) {
        CouponTemplateDO template = couponTemplateMapper.selectById(templateId);
        if (template == null) {
            throw exception0(400, "优惠券模板不存在");
        }
        CouponShareDO share = CouponShareDO.builder()
                .templateId(templateId).userId(userId)
                .token(IdUtil.fastSimpleUUID())
                .maxCount(100).takenCount(0)
                .expireTime(LocalDateTime.now().plusDays(7))
                .status(0)
                .build();
        couponShareMapper.insert(share);
        Map<String, Object> result = new HashMap<>();
        result.put("token", share.getToken());
        result.put("path", "/pages/coupon/share?token=" + share.getToken());
        result.put("expireTime", share.getExpireTime());
        return result;
    }

    @Override
    public Map<String, Object> getShare(String token) {
        CouponShareDO share = validatedShare(token);
        CouponTemplateDO template = couponTemplateMapper.selectById(share.getTemplateId());
        Map<String, Object> result = new HashMap<>();
        result.put("templateId", share.getTemplateId());
        result.put("takenCount", share.getTakenCount());
        result.put("maxCount", share.getMaxCount());
        result.put("expireTime", share.getExpireTime());
        result.put("remainCount", Math.max(0, share.getMaxCount() - share.getTakenCount()));
        if (template != null) {
            result.put("name", template.getName());
            result.put("description", template.getDescription());
            result.put("usePrice", template.getUsePrice());
            result.put("discountPrice", template.getDiscountPrice());
            result.put("discountPercent", template.getDiscountPercent());
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void receive(Long userId, String token) {
        CouponShareDO share = validatedShare(token);
        if (share.getTakenCount() >= share.getMaxCount()) {
            throw exception0(400, "该分享券已被领完");
        }
        // 发券（模板的每人限领在 takeCoupon 中校验，重复领取会抛业务异常）
        couponService.takeCouponByUser(share.getTemplateId(), userId);
        couponShareMapper.updateById(CouponShareDO.builder().id(share.getId())
                .takenCount(share.getTakenCount() + 1).build());
    }

    private CouponShareDO validatedShare(String token) {
        if (StrUtil.isBlank(token)) {
            throw exception0(400, "分享令牌不能为空");
        }
        CouponShareDO share = couponShareMapper.selectByToken(token);
        if (share == null || !Integer.valueOf(0).equals(share.getStatus())) {
            throw exception0(400, "分享链接已失效");
        }
        if (share.getExpireTime() != null && share.getExpireTime().isBefore(LocalDateTime.now())) {
            throw exception0(400, "分享链接已过期");
        }
        return share;
    }

}

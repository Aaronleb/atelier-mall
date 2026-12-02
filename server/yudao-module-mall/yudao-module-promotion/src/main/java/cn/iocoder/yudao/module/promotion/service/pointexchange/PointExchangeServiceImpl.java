package cn.iocoder.yudao.module.promotion.service.pointexchange;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.member.api.point.MemberPointApi;
import cn.iocoder.yudao.module.member.api.user.MemberUserApi;
import cn.iocoder.yudao.module.member.api.user.dto.MemberUserRespDTO;
import cn.iocoder.yudao.module.promotion.controller.admin.pointexchange.vo.PointExchangeRecordPageReqVO;
import cn.iocoder.yudao.module.promotion.controller.admin.pointexchange.vo.PointExchangeRuleSaveReqVO;
import cn.iocoder.yudao.module.promotion.controller.app.pointexchange.vo.AppPointExchangeRuleRespVO;
import cn.iocoder.yudao.module.promotion.dal.dataobject.pointexchange.PointExchangeRecordDO;
import cn.iocoder.yudao.module.promotion.dal.dataobject.pointexchange.PointExchangeRuleDO;
import cn.iocoder.yudao.module.promotion.dal.mysql.pointexchange.PointExchangeRecordMapper;
import cn.iocoder.yudao.module.promotion.dal.mysql.pointexchange.PointExchangeRuleMapper;
import cn.iocoder.yudao.module.promotion.service.coupon.CouponService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.*;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception0;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;

/**
 * 积分兑券 Service 实现类（PRD E03）
 */
@Service
@Validated
@Slf4j
public class PointExchangeServiceImpl implements PointExchangeService {

    /** 积分兑券业务类型（复用管理员调整，便于流水可查） */
    private static final Integer POINT_BIZ_TYPE = 2;

    @Resource
    private PointExchangeRuleMapper ruleMapper;
    @Resource
    private PointExchangeRecordMapper recordMapper;
    @Resource
    private MemberPointApi memberPointApi;
    @Resource
    private MemberUserApi memberUserApi;
    @Resource
    private CouponService couponService;

    @Override
    public List<AppPointExchangeRuleRespVO> getRuleList(Long userId) {
        List<PointExchangeRuleDO> rules = ruleMapper.selectEnabledList();
        if (rules.isEmpty()) {
            return Collections.emptyList();
        }
        MemberUserRespDTO user = memberUserApi.getUser(userId);
        int point = user == null || user.getPoint() == null ? 0 : user.getPoint();
        List<AppPointExchangeRuleRespVO> result = new ArrayList<>();
        for (PointExchangeRuleDO rule : rules) {
            AppPointExchangeRuleRespVO vo = BeanUtils.toBean(rule, AppPointExchangeRuleRespVO.class);
            int exchanged = (int) recordMapper.countByUserAndRule(userId, rule.getId());
            vo.setExchangedCount(exchanged);
            int limit = rule.getPerUserLimit() == null ? 1 : rule.getPerUserLimit();
            vo.setCanExchange(exchanged < limit && point >= rule.getPointCost());
            result.add(vo);
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long exchange(Long userId, Long ruleId) {
        PointExchangeRuleDO rule = ruleMapper.selectById(ruleId);
        if (rule == null || !Objects.equals(0, rule.getStatus())) {
            throw exception0(400, "兑换规则不存在或已停用");
        }
        int limit = rule.getPerUserLimit() == null ? 1 : rule.getPerUserLimit();
        if (recordMapper.countByUserAndRule(userId, ruleId) >= limit) {
            throw exception0(400, "已达到每人限兑次数");
        }
        MemberUserRespDTO user = memberUserApi.getUser(userId);
        if (user == null) {
            throw exception0(400, "用户不存在");
        }
        if (user.getPoint() == null || user.getPoint() < rule.getPointCost()) {
            throw exception0(400, "积分不足，无法兑换");
        }
        // 1. 扣减积分
        memberPointApi.reducePoint(userId, rule.getPointCost(), POINT_BIZ_TYPE,
                "point-exchange-" + ruleId + "-" + System.currentTimeMillis());
        // 2. 发放优惠券
        List<Long> couponIds = couponService.takeCouponsByAdmin(
                Collections.singletonMap(rule.getCouponTemplateId(), 1), userId);
        Long couponId = couponIds.isEmpty() ? null : couponIds.get(0);
        if (couponId == null) {
            // 发券失败时回滚积分
            memberPointApi.addPoint(userId, rule.getPointCost(), POINT_BIZ_TYPE,
                    "point-exchange-refund-" + ruleId + "-" + System.currentTimeMillis());
            throw exception0(400, "优惠券库存不足，兑换失败");
        }
        // 3. 记录兑换
        recordMapper.insert(PointExchangeRecordDO.builder().userId(userId).ruleId(ruleId)
                .couponId(couponId).couponTemplateId(rule.getCouponTemplateId())
                .pointCost(rule.getPointCost()).build());
        return couponId;
    }

    @Override
    public List<PointExchangeRuleDO> getRuleListAll() {
        return ruleMapper.selectListAll();
    }

    @Override
    public Long createRule(PointExchangeRuleSaveReqVO reqVO) {
        PointExchangeRuleDO rule = BeanUtils.toBean(reqVO, PointExchangeRuleDO.class);
        if (rule.getPerUserLimit() == null) {
            rule.setPerUserLimit(1);
        }
        if (rule.getStatus() == null) {
            rule.setStatus(0);
        }
        ruleMapper.insert(rule);
        return rule.getId();
    }

    @Override
    public void updateRule(PointExchangeRuleSaveReqVO reqVO) {
        if (reqVO.getId() == null || ruleMapper.selectById(reqVO.getId()) == null) {
            throw exception0(400, "兑换规则不存在");
        }
        ruleMapper.updateById(BeanUtils.toBean(reqVO, PointExchangeRuleDO.class));
    }

    @Override
    public void deleteRule(Long id) {
        ruleMapper.deleteById(id);
    }

    @Override
    public PageResult<PointExchangeRecordDO> getRecordPage(PointExchangeRecordPageReqVO reqVO) {
        return recordMapper.selectPage(reqVO);
    }

}

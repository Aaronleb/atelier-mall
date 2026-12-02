package cn.iocoder.yudao.module.promotion.service.pointexchange;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.promotion.controller.admin.pointexchange.vo.PointExchangeRecordPageReqVO;
import cn.iocoder.yudao.module.promotion.controller.admin.pointexchange.vo.PointExchangeRuleSaveReqVO;
import cn.iocoder.yudao.module.promotion.controller.app.pointexchange.vo.AppPointExchangeRuleRespVO;
import cn.iocoder.yudao.module.promotion.dal.dataobject.pointexchange.PointExchangeRecordDO;
import cn.iocoder.yudao.module.promotion.dal.dataobject.pointexchange.PointExchangeRuleDO;

import java.util.List;

/**
 * 积分兑券 Service 接口（PRD E03）
 */
public interface PointExchangeService {

    List<AppPointExchangeRuleRespVO> getRuleList(Long userId);

    /**
     * 积分兑换优惠券
     *
     * @return 优惠券编号
     */
    Long exchange(Long userId, Long ruleId);

    // ========== 管理后台 ==========

    List<PointExchangeRuleDO> getRuleListAll();

    Long createRule(PointExchangeRuleSaveReqVO reqVO);

    void updateRule(PointExchangeRuleSaveReqVO reqVO);

    void deleteRule(Long id);

    PageResult<PointExchangeRecordDO> getRecordPage(PointExchangeRecordPageReqVO reqVO);

}

package cn.iocoder.yudao.module.trade.dal.mysql.referral;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.trade.controller.admin.referral.vo.TradeReferralAuditPageReqVO;
import cn.iocoder.yudao.module.trade.dal.dataobject.referral.TradeMemberReferralAuditDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TradeMemberReferralAuditMapper extends BaseMapperX<TradeMemberReferralAuditDO> {

    default PageResult<TradeMemberReferralAuditDO> selectPage(TradeReferralAuditPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<TradeMemberReferralAuditDO>()
                .eqIfPresent(TradeMemberReferralAuditDO::getReferralId, reqVO.getReferralId())
                .eqIfPresent(TradeMemberReferralAuditDO::getInviteeUserId, reqVO.getInviteeUserId())
                .betweenIfPresent(TradeMemberReferralAuditDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(TradeMemberReferralAuditDO::getId));
    }

}

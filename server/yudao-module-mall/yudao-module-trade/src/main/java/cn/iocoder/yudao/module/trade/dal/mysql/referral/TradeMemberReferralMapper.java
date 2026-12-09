package cn.iocoder.yudao.module.trade.dal.mysql.referral;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.trade.controller.admin.referral.vo.TradeReferralPageReqVO;
import cn.iocoder.yudao.module.trade.dal.dataobject.referral.TradeMemberReferralDO;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface TradeMemberReferralMapper extends BaseMapperX<TradeMemberReferralDO> {

    default TradeMemberReferralDO selectByInviteeUserId(Long inviteeUserId) {
        return selectOne(TradeMemberReferralDO::getInviteeUserId, inviteeUserId);
    }

    default TradeMemberReferralDO selectByFirstOrderId(Long firstOrderId) {
        return selectOne(TradeMemberReferralDO::getFirstOrderId, firstOrderId);
    }

    default PageResult<TradeMemberReferralDO> selectPageByReferrer(Long referrerUserId, PageParam pageParam) {
        return selectPage(pageParam, new LambdaQueryWrapperX<TradeMemberReferralDO>()
                .eq(TradeMemberReferralDO::getReferrerUserId, referrerUserId)
                .orderByDesc(TradeMemberReferralDO::getId));
    }

    default Long selectCountByReferrer(Long referrerUserId) {
        return selectCount(TradeMemberReferralDO::getReferrerUserId, referrerUserId);
    }

    default List<TradeMemberReferralDO> selectListByReferrerAndStatus(Long referrerUserId, String status) {
        return selectList(new LambdaQueryWrapperX<TradeMemberReferralDO>()
                .eq(TradeMemberReferralDO::getReferrerUserId, referrerUserId)
                .eq(TradeMemberReferralDO::getStatus, status));
    }

    default int updateByIdAndStatus(Long id, String whereStatus, TradeMemberReferralDO updateObj) {
        return update(updateObj, new LambdaUpdateWrapper<TradeMemberReferralDO>()
                .eq(TradeMemberReferralDO::getId, id)
                .eq(TradeMemberReferralDO::getStatus, whereStatus));
    }

    default PageResult<TradeMemberReferralDO> selectAdminPage(TradeReferralPageReqVO reqVO) {
        return selectPage(reqVO, buildAdminQuery(reqVO));
    }

    default List<TradeMemberReferralDO> selectAdminList(TradeReferralPageReqVO reqVO) {
        return selectList(buildAdminQuery(reqVO));
    }

    default LambdaQueryWrapperX<TradeMemberReferralDO> buildAdminQuery(TradeReferralPageReqVO reqVO) {
        return new LambdaQueryWrapperX<TradeMemberReferralDO>()
                .eqIfPresent(TradeMemberReferralDO::getReferrerUserId, reqVO.getReferrerUserId())
                .eqIfPresent(TradeMemberReferralDO::getInviteeUserId, reqVO.getInviteeUserId())
                .eqIfPresent(TradeMemberReferralDO::getStatus, reqVO.getStatus())
                .likeIfPresent(TradeMemberReferralDO::getEntryCode, reqVO.getEntryCode())
                .eqIfPresent(TradeMemberReferralDO::getFirstOrderId, reqVO.getFirstOrderId())
                .betweenIfPresent(TradeMemberReferralDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(TradeMemberReferralDO::getId);
    }

}

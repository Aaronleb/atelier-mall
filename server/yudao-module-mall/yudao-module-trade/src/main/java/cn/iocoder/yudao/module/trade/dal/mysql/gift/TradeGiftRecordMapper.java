package cn.iocoder.yudao.module.trade.dal.mysql.gift;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.trade.controller.admin.gift.vo.TradeGiftPageReqVO;
import cn.iocoder.yudao.module.trade.dal.dataobject.gift.TradeGiftRecordDO;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;
import java.util.List;

/**
 * V2 社交送礼记录 Mapper
 */
@Mapper
public interface TradeGiftRecordMapper extends BaseMapperX<TradeGiftRecordDO> {

    default TradeGiftRecordDO selectByOrderId(Long orderId) {
        return selectOne(TradeGiftRecordDO::getOrderId, orderId);
    }

    default TradeGiftRecordDO selectByGiftToken(String giftToken) {
        return selectOne(TradeGiftRecordDO::getGiftToken, giftToken);
    }

    /**
     * 原子条件更新：仅当 gift_status = expectedStatus 且 version = expectedVersion 时推进终态
     * 用于收礼领取与超时取消并发竞争的严格互斥。
     */
    default int updateByIdAndStatusAndVersion(Long id, String expectedStatus, Integer expectedVersion,
                                              TradeGiftRecordDO updateObj) {
        int nextVersion = (expectedVersion == null ? 0 : expectedVersion) + 1;
        updateObj.setVersion(nextVersion);
        return update(updateObj, new LambdaUpdateWrapper<TradeGiftRecordDO>()
                .eq(TradeGiftRecordDO::getId, id)
                .eq(TradeGiftRecordDO::getGiftStatus, expectedStatus)
                .eq(TradeGiftRecordDO::getVersion, expectedVersion));
    }

    /**
     * 查询所有已过期但仍为 UNCLAIMED 状态的礼赠记录
     */
    default List<TradeGiftRecordDO> selectExpiredUnclaimedList(LocalDateTime now) {
        return selectList(new LambdaQueryWrapperX<TradeGiftRecordDO>()
                .eq(TradeGiftRecordDO::getGiftStatus, "UNCLAIMED")
                .isNotNull(TradeGiftRecordDO::getExpireTime)
                .le(TradeGiftRecordDO::getExpireTime, now));
    }

    default PageResult<TradeGiftRecordDO> selectPage(TradeGiftPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<TradeGiftRecordDO>()
                .eqIfPresent(TradeGiftRecordDO::getPayerUserId, reqVO.getPayerUserId())
                .eqIfPresent(TradeGiftRecordDO::getReceiverUserId, reqVO.getReceiverUserId())
                .eqIfPresent(TradeGiftRecordDO::getOrderId, reqVO.getOrderId())
                .likeIfPresent(TradeGiftRecordDO::getOrderNo, reqVO.getOrderNo())
                .eqIfPresent(TradeGiftRecordDO::getGiftStatus, reqVO.getGiftStatus())
                .eqIfPresent(TradeGiftRecordDO::getPointGrantStatus, reqVO.getPointGrantStatus())
                .betweenIfPresent(TradeGiftRecordDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(TradeGiftRecordDO::getId));
    }

}

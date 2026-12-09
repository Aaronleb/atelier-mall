package cn.iocoder.yudao.module.trade.dal.mysql.payreconcile;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.trade.controller.admin.payreconcile.vo.TradePayReconcileExceptionPageReqVO;
import cn.iocoder.yudao.module.trade.dal.dataobject.payreconcile.TradePayReconcileExceptionDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TradePayReconcileExceptionMapper extends BaseMapperX<TradePayReconcileExceptionDO> {

    default PageResult<TradePayReconcileExceptionDO> selectPage(TradePayReconcileExceptionPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<TradePayReconcileExceptionDO>()
                .eqIfPresent(TradePayReconcileExceptionDO::getOrderId, reqVO.getOrderId())
                .likeIfPresent(TradePayReconcileExceptionDO::getOrderNo, reqVO.getOrderNo())
                .eqIfPresent(TradePayReconcileExceptionDO::getPayOrderId, reqVO.getPayOrderId())
                .eqIfPresent(TradePayReconcileExceptionDO::getExceptionType, reqVO.getExceptionType())
                .eqIfPresent(TradePayReconcileExceptionDO::getHandleStatus, reqVO.getHandleStatus())
                .betweenIfPresent(TradePayReconcileExceptionDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(TradePayReconcileExceptionDO::getId));
    }

    default TradePayReconcileExceptionDO selectLatestByOrderId(Long orderId) {
        return selectOne(new LambdaQueryWrapperX<TradePayReconcileExceptionDO>()
                .eq(TradePayReconcileExceptionDO::getOrderId, orderId)
                .orderByDesc(TradePayReconcileExceptionDO::getId)
                .last("LIMIT 1"));
    }

}

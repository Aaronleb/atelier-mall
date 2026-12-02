package cn.iocoder.yudao.module.trade.dal.mysql.invoice;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.trade.controller.admin.invoice.vo.TradeInvoicePageReqVO;
import cn.iocoder.yudao.module.trade.dal.dataobject.invoice.TradeInvoiceDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface TradeInvoiceMapper extends BaseMapperX<TradeInvoiceDO> {

    default PageResult<TradeInvoiceDO> selectPage(TradeInvoicePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<TradeInvoiceDO>()
                .eqIfPresent(TradeInvoiceDO::getUserId, reqVO.getUserId())
                .eqIfPresent(TradeInvoiceDO::getOrderId, reqVO.getOrderId())
                .eqIfPresent(TradeInvoiceDO::getStatus, reqVO.getStatus())
                .eqIfPresent(TradeInvoiceDO::getType, reqVO.getType())
                .orderByDesc(TradeInvoiceDO::getId));
    }

    default List<TradeInvoiceDO> selectListByUserId(Long userId) {
        return selectList(new LambdaQueryWrapperX<TradeInvoiceDO>()
                .eq(TradeInvoiceDO::getUserId, userId)
                .orderByDesc(TradeInvoiceDO::getId));
    }

    default TradeInvoiceDO selectByOrderId(Long orderId) {
        return selectOne(TradeInvoiceDO::getOrderId, orderId);
    }

}

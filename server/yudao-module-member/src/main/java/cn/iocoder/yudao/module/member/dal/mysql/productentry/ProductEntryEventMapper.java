package cn.iocoder.yudao.module.member.dal.mysql.productentry;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.member.dal.dataobject.productentry.ProductEntryEventDO;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface ProductEntryEventMapper extends BaseMapperX<ProductEntryEventDO> {

    default List<ProductEntryEventDO> selectListForStats(Long entryId, String channelCode, Long spuId,
                                                         LocalDateTime startTime, LocalDateTime endTime) {
        return selectList(new LambdaQueryWrapperX<ProductEntryEventDO>()
                .eqIfPresent(ProductEntryEventDO::getEntryId, entryId)
                .eqIfPresent(ProductEntryEventDO::getChannelCode, channelCode)
                .eqIfPresent(ProductEntryEventDO::getSpuId, spuId)
                .geIfPresent(ProductEntryEventDO::getEventTime, startTime)
                .leIfPresent(ProductEntryEventDO::getEventTime, endTime)
                .orderByAsc(ProductEntryEventDO::getId));
    }

    default boolean existsOrderPaid(Long entryId, Long orderId) {
        return selectCount(new LambdaQueryWrapperX<ProductEntryEventDO>()
                .eq(ProductEntryEventDO::getEntryId, entryId)
                .eq(ProductEntryEventDO::getOrderId, orderId)
                .eq(ProductEntryEventDO::getEventType, "ORDER_PAID")) > 0;
    }

    default ProductEntryEventDO selectLatestVisitByVisitorId(String visitorId) {
        return selectOne(new LambdaQueryWrapperX<ProductEntryEventDO>()
                .eq(ProductEntryEventDO::getVisitorId, visitorId)
                .eq(ProductEntryEventDO::getEventType, "VISIT")
                .eq(ProductEntryEventDO::getRecognizeStatus, "VALID")
                .orderByDesc(ProductEntryEventDO::getEventTime)
                .orderByDesc(ProductEntryEventDO::getId)
                .last("LIMIT 1"));
    }

}

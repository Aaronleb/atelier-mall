package cn.iocoder.yudao.module.trade.dal.mysql.gift;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.trade.dal.dataobject.gift.TradeGiftAuditLogDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * V2 社交送礼审计日志 Mapper
 */
@Mapper
public interface TradeGiftAuditLogMapper extends BaseMapperX<TradeGiftAuditLogDO> {
}

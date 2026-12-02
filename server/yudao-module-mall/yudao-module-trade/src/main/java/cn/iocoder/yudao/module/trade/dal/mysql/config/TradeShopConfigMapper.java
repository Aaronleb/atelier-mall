package cn.iocoder.yudao.module.trade.dal.mysql.config;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.trade.dal.dataobject.config.TradeShopConfigDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TradeShopConfigMapper extends BaseMapperX<TradeShopConfigDO> {

    default TradeShopConfigDO selectOne() {
        return selectOne(new LambdaQueryWrapperX<TradeShopConfigDO>().last("LIMIT 1"));
    }

}

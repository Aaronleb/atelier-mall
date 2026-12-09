package cn.iocoder.yudao.module.trade.dal.mysql.brokerage;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.trade.dal.dataobject.brokerage.TradeCaptainApplyLogDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface TradeCaptainApplyLogMapper extends BaseMapperX<TradeCaptainApplyLogDO> {

    default List<TradeCaptainApplyLogDO> selectListByApplyId(Long applyId) {
        return selectList(new LambdaQueryWrapperX<TradeCaptainApplyLogDO>()
                .eq(TradeCaptainApplyLogDO::getApplyId, applyId)
                .orderByDesc(TradeCaptainApplyLogDO::getId));
    }

}

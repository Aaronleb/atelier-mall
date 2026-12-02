package cn.iocoder.yudao.module.promotion.dal.mysql.pointexchange;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.promotion.dal.dataobject.pointexchange.PointExchangeRuleDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface PointExchangeRuleMapper extends BaseMapperX<PointExchangeRuleDO> {

    default List<PointExchangeRuleDO> selectEnabledList() {
        return selectList(new LambdaQueryWrapperX<PointExchangeRuleDO>()
                .eq(PointExchangeRuleDO::getStatus, 0)
                .orderByAsc(PointExchangeRuleDO::getSort));
    }

    default List<PointExchangeRuleDO> selectListAll() {
        return selectList(new LambdaQueryWrapperX<PointExchangeRuleDO>()
                .orderByAsc(PointExchangeRuleDO::getSort));
    }

}

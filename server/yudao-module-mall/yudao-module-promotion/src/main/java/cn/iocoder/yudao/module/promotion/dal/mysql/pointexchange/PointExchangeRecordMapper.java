package cn.iocoder.yudao.module.promotion.dal.mysql.pointexchange;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.promotion.controller.admin.pointexchange.vo.PointExchangeRecordPageReqVO;
import cn.iocoder.yudao.module.promotion.dal.dataobject.pointexchange.PointExchangeRecordDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PointExchangeRecordMapper extends BaseMapperX<PointExchangeRecordDO> {

    default long countByUserAndRule(Long userId, Long ruleId) {
        return selectCount(new LambdaQueryWrapperX<PointExchangeRecordDO>()
                .eq(PointExchangeRecordDO::getUserId, userId)
                .eq(PointExchangeRecordDO::getRuleId, ruleId));
    }

    default PageResult<PointExchangeRecordDO> selectPage(PointExchangeRecordPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<PointExchangeRecordDO>()
                .eqIfPresent(PointExchangeRecordDO::getUserId, reqVO.getUserId())
                .eqIfPresent(PointExchangeRecordDO::getRuleId, reqVO.getRuleId())
                .orderByDesc(PointExchangeRecordDO::getId));
    }

}

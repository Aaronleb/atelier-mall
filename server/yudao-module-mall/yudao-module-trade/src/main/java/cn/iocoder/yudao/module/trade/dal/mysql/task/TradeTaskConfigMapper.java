package cn.iocoder.yudao.module.trade.dal.mysql.task;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.trade.controller.admin.task.vo.TradeTaskPageReqVO;
import cn.iocoder.yudao.module.trade.dal.dataobject.task.TradeTaskConfigDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface TradeTaskConfigMapper extends BaseMapperX<TradeTaskConfigDO> {

    default List<TradeTaskConfigDO> selectEnabledList() {
        return selectList(new LambdaQueryWrapperX<TradeTaskConfigDO>()
                .eq(TradeTaskConfigDO::getStatus, 0)
                .orderByDesc(TradeTaskConfigDO::getWeight));
    }

    default PageResult<TradeTaskConfigDO> selectPage(TradeTaskPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<TradeTaskConfigDO>()
                .eqIfPresent(TradeTaskConfigDO::getType, reqVO.getType())
                .eqIfPresent(TradeTaskConfigDO::getStatus, reqVO.getStatus())
                .likeIfPresent(TradeTaskConfigDO::getName, reqVO.getName())
                .orderByDesc(TradeTaskConfigDO::getWeight));
    }

}

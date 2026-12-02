package cn.iocoder.yudao.module.trade.dal.mysql.task;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.trade.controller.admin.task.vo.TradeTaskRecordPageReqVO;
import cn.iocoder.yudao.module.trade.dal.dataobject.task.TradeTaskRecordDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface TradeTaskRecordMapper extends BaseMapperX<TradeTaskRecordDO> {

    default TradeTaskRecordDO selectByUserIdAndTaskId(Long userId, Long taskId) {
        return selectOne(new LambdaQueryWrapperX<TradeTaskRecordDO>()
                .eq(TradeTaskRecordDO::getUserId, userId)
                .eq(TradeTaskRecordDO::getTaskId, taskId));
    }

    default List<TradeTaskRecordDO> selectListByUserId(Long userId) {
        return selectList(new LambdaQueryWrapperX<TradeTaskRecordDO>()
                .eq(TradeTaskRecordDO::getUserId, userId));
    }

    default PageResult<TradeTaskRecordDO> selectPage(TradeTaskRecordPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<TradeTaskRecordDO>()
                .eqIfPresent(TradeTaskRecordDO::getUserId, reqVO.getUserId())
                .eqIfPresent(TradeTaskRecordDO::getTaskType, reqVO.getTaskType())
                .orderByDesc(TradeTaskRecordDO::getId));
    }

}

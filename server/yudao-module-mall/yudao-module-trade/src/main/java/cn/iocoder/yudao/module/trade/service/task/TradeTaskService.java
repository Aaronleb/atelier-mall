package cn.iocoder.yudao.module.trade.service.task;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.trade.controller.admin.task.vo.TradeTaskConfigSaveReqVO;
import cn.iocoder.yudao.module.trade.controller.admin.task.vo.TradeTaskPageReqVO;
import cn.iocoder.yudao.module.trade.controller.admin.task.vo.TradeTaskRecordPageReqVO;
import cn.iocoder.yudao.module.trade.controller.app.task.vo.AppTradeTaskRespVO;
import cn.iocoder.yudao.module.trade.dal.dataobject.task.TradeTaskConfigDO;
import cn.iocoder.yudao.module.trade.dal.dataobject.task.TradeTaskRecordDO;

import java.util.List;

/**
 * 任务奖励 Service 接口
 */
public interface TradeTaskService {

    /**
     * 获得用户的任务列表（含完成状态）
     */
    List<AppTradeTaskRespVO> getTaskList(Long userId);

    /**
     * 领取任务奖励
     */
    void claimTask(Long userId, Long taskId);

    // ========== 管理后台 ==========

    PageResult<TradeTaskConfigDO> getConfigPage(TradeTaskPageReqVO reqVO);

    List<TradeTaskConfigDO> getConfigList();

    Long createConfig(TradeTaskConfigSaveReqVO reqVO);

    void updateConfig(TradeTaskConfigSaveReqVO reqVO);

    void deleteConfig(Long id);

    PageResult<TradeTaskRecordDO> getRecordPage(TradeTaskRecordPageReqVO reqVO);

}

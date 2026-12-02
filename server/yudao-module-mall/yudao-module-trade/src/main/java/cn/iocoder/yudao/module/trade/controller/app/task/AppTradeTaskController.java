package cn.iocoder.yudao.module.trade.controller.app.task;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.trade.controller.app.task.vo.AppTradeTaskRespVO;
import cn.iocoder.yudao.module.trade.service.task.TradeTaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "用户 App - 任务奖励")
@RestController
@RequestMapping("/trade/task")
@Validated
public class AppTradeTaskController {

    @Resource
    private TradeTaskService tradeTaskService;

    @GetMapping("/list")
    @Operation(summary = "获得我的任务列表")
    public CommonResult<List<AppTradeTaskRespVO>> getTaskList() {
        return success(tradeTaskService.getTaskList(getLoginUserId()));
    }

    @PostMapping("/claim")
    @Operation(summary = "领取任务奖励")
    @Parameter(name = "taskId", description = "任务编号", required = true)
    public CommonResult<Boolean> claimTask(@RequestParam("taskId") Long taskId) {
        tradeTaskService.claimTask(getLoginUserId(), taskId);
        return success(true);
    }

}

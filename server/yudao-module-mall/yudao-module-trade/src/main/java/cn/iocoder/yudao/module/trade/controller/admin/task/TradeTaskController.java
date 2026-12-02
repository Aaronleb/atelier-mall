package cn.iocoder.yudao.module.trade.controller.admin.task;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.trade.controller.admin.task.vo.TradeTaskConfigSaveReqVO;
import cn.iocoder.yudao.module.trade.controller.admin.task.vo.TradeTaskPageReqVO;
import cn.iocoder.yudao.module.trade.controller.admin.task.vo.TradeTaskRecordPageReqVO;
import cn.iocoder.yudao.module.trade.dal.dataobject.task.TradeTaskConfigDO;
import cn.iocoder.yudao.module.trade.dal.dataobject.task.TradeTaskRecordDO;
import cn.iocoder.yudao.module.trade.service.task.TradeTaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 任务奖励")
@RestController
@RequestMapping("/trade/task")
@Validated
public class TradeTaskController {

    @Resource
    private TradeTaskService tradeTaskService;

    @GetMapping("/page")
    @Operation(summary = "获得任务配置分页")
    @PreAuthorize("@ss.hasPermission('promotion:task:query')")
    public CommonResult<PageResult<TradeTaskConfigDO>> getTaskPage(@Valid TradeTaskPageReqVO pageReqVO) {
        return success(tradeTaskService.getConfigPage(pageReqVO));
    }

    @GetMapping("/list")
    @Operation(summary = "获得启用的任务配置列表")
    @PreAuthorize("@ss.hasPermission('promotion:task:query')")
    public CommonResult<List<TradeTaskConfigDO>> getTaskList() {
        return success(tradeTaskService.getConfigList());
    }

    @PostMapping("/create")
    @Operation(summary = "创建任务配置")
    @PreAuthorize("@ss.hasPermission('promotion:task:update')")
    public CommonResult<Long> createTask(@Valid @RequestBody TradeTaskConfigSaveReqVO reqVO) {
        return success(tradeTaskService.createConfig(reqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新任务配置")
    @PreAuthorize("@ss.hasPermission('promotion:task:update')")
    public CommonResult<Boolean> updateTask(@Valid @RequestBody TradeTaskConfigSaveReqVO reqVO) {
        tradeTaskService.updateConfig(reqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除任务配置")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('promotion:task:update')")
    public CommonResult<Boolean> deleteTask(@RequestParam("id") Long id) {
        tradeTaskService.deleteConfig(id);
        return success(true);
    }

    @GetMapping("/record/page")
    @Operation(summary = "获得任务领取记录分页")
    @PreAuthorize("@ss.hasPermission('promotion:task:query')")
    public CommonResult<PageResult<TradeTaskRecordDO>> getTaskRecordPage(@Valid TradeTaskRecordPageReqVO pageReqVO) {
        return success(tradeTaskService.getRecordPage(pageReqVO));
    }

}

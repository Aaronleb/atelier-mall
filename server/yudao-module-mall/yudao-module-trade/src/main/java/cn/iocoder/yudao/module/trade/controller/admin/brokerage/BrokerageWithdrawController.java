package cn.iocoder.yudao.module.trade.controller.admin.brokerage;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.module.member.api.user.MemberUserApi;
import cn.iocoder.yudao.module.member.api.user.dto.MemberUserRespDTO;
import cn.iocoder.yudao.module.pay.api.notify.dto.PayTransferNotifyReqDTO;
import cn.iocoder.yudao.module.trade.controller.admin.brokerage.vo.withdraw.*;
import cn.iocoder.yudao.module.trade.convert.brokerage.BrokerageWithdrawConvert;
import cn.iocoder.yudao.module.trade.dal.dataobject.brokerage.BrokerageWithdrawDO;
import cn.iocoder.yudao.module.trade.enums.brokerage.BrokerageWithdrawStatusEnum;
import cn.iocoder.yudao.module.trade.service.brokerage.BrokerageWithdrawService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.PermitAll;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import java.io.IOException;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertSet;
import static cn.iocoder.yudao.framework.common.util.servlet.ServletUtils.getClientIP;

@Tag(name = "管理后台 - 佣金提现")
@RestController
@RequestMapping("/trade/brokerage-withdraw")
@Validated
@Slf4j
public class BrokerageWithdrawController {

    @Resource
    private BrokerageWithdrawService brokerageWithdrawService;

    @Resource
    private MemberUserApi memberUserApi;

    @PutMapping("/approve")
    @Operation(summary = "通过申请")
    @PreAuthorize("@ss.hasPermission('trade:brokerage-withdraw:audit')")
    public CommonResult<Boolean> approveBrokerageWithdraw(@RequestParam("id") Long id) {
        brokerageWithdrawService.auditBrokerageWithdraw(id,
                BrokerageWithdrawStatusEnum.AUDIT_SUCCESS, "", getClientIP());
        return success(true);
    }

    @PutMapping("/reject")
    @Operation(summary = "驳回申请")
    @PreAuthorize("@ss.hasPermission('trade:brokerage-withdraw:audit')")
    public CommonResult<Boolean> rejectBrokerageWithdraw(@Valid @RequestBody BrokerageWithdrawRejectReqVO reqVO) {
        brokerageWithdrawService.auditBrokerageWithdraw(reqVO.getId(),
                BrokerageWithdrawStatusEnum.AUDIT_FAIL, reqVO.getAuditReason(), getClientIP());
        return success(true);
    }

    @PutMapping("/settle-success")
    @Operation(summary = "财务结算确认打款成功（与审核权限分离，须提供打款回执）")
    @PreAuthorize("@ss.hasPermission('trade:brokerage-withdraw:settle')")
    public CommonResult<Boolean> settleSuccess(@Valid @RequestBody BrokerageWithdrawSettleReqVO reqVO) {
        String settler = String.valueOf(SecurityFrameworkUtils.getLoginUserId());
        brokerageWithdrawService.settleBrokerageWithdrawSuccess(
                reqVO.getId(), reqVO.getSettleBatchNo(), reqVO.getSettleReceiptNo(), settler);
        return success(true);
    }

    @PutMapping("/settle-fail")
    @Operation(summary = "财务结算记录失败并按规则恢复余额（与审核权限分离）")
    @PreAuthorize("@ss.hasPermission('trade:brokerage-withdraw:settle')")
    public CommonResult<Boolean> settleFail(@Valid @RequestBody BrokerageWithdrawSettleReqVO reqVO) {
        String settler = String.valueOf(SecurityFrameworkUtils.getLoginUserId());
        brokerageWithdrawService.settleBrokerageWithdrawFail(
                reqVO.getId(), reqVO.getSettleBatchNo(), reqVO.getFailReason(), reqVO.getRestoreBalance(), settler);
        return success(true);
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出财务提现结算对账单")
    @PreAuthorize("@ss.hasPermission('trade:brokerage-withdraw:export')")
    public void exportWithdrawExcel(@Valid BrokerageWithdrawPageReqVO pageVO, HttpServletResponse response) throws IOException {
        List<BrokerageWithdrawDO> list = brokerageWithdrawService.getBrokerageWithdrawExportList(pageVO);
        Map<Long, MemberUserRespDTO> userMap = memberUserApi.getUserMap(
                convertSet(list, BrokerageWithdrawDO::getUserId));
        List<BrokerageWithdrawExportRespVO> exportList = list.stream().map(item -> {
            BrokerageWithdrawExportRespVO vo = BeanUtils.toBean(item, BrokerageWithdrawExportRespVO.class);
            vo.setStatusCode(BrokerageWithdrawService.toV2StatusCode(item.getStatus()));
            MemberUserRespDTO user = userMap.get(item.getUserId());
            vo.setUserNickname(user != null ? user.getNickname() : "");
            return vo;
        }).toList();
        ExcelUtils.write(response, "团长佣金提现结算对账单.xls", "结算记录", BrokerageWithdrawExportRespVO.class, exportList);
    }

    @GetMapping("/get")
    @Operation(summary = "获得佣金提现")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('trade:brokerage-withdraw:query')")
    public CommonResult<BrokerageWithdrawRespVO> getBrokerageWithdraw(@RequestParam("id") Long id) {
        BrokerageWithdrawDO brokerageWithdraw = brokerageWithdrawService.getBrokerageWithdraw(id);
        BrokerageWithdrawRespVO respVO = BrokerageWithdrawConvert.INSTANCE.convert(brokerageWithdraw);
        if (respVO != null) {
            respVO.setStatusCode(BrokerageWithdrawService.toV2StatusCode(respVO.getStatus()));
        }
        return success(respVO);
    }

    @GetMapping("/page")
    @Operation(summary = "获得佣金提现分页")
    @PreAuthorize("@ss.hasPermission('trade:brokerage-withdraw:query')")
    public CommonResult<PageResult<BrokerageWithdrawRespVO>> getBrokerageWithdrawPage(@Valid BrokerageWithdrawPageReqVO pageVO) {
        // 分页查询
        PageResult<BrokerageWithdrawDO> pageResult = brokerageWithdrawService.getBrokerageWithdrawPage(pageVO);

        // 拼接信息
        Map<Long, MemberUserRespDTO> userMap = memberUserApi.getUserMap(
                convertSet(pageResult.getList(), BrokerageWithdrawDO::getUserId));
        PageResult<BrokerageWithdrawRespVO> result = BrokerageWithdrawConvert.INSTANCE.convertPage(pageResult, userMap);
        if (result != null && result.getList() != null) {
            result.getList().forEach(vo -> vo.setStatusCode(BrokerageWithdrawService.toV2StatusCode(vo.getStatus())));
        }
        return success(result);
    }

    @PostMapping("/update-transferred")
    @Operation(summary = "更新佣金提现的转账结果") // 由 pay-module 支付服务，进行回调，可见 PayNotifyJob
    @PermitAll // 无需登录，安全由 BrokerageWithdrawService 内部校验实现
    public CommonResult<Boolean> updateBrokerageWithdrawTransferred(@RequestBody PayTransferNotifyReqDTO notifyReqDTO) {
        log.info("[updateAfterRefund][notifyReqDTO({})]", notifyReqDTO);
        brokerageWithdrawService.updateBrokerageWithdrawTransferred(
                Long.parseLong(notifyReqDTO.getMerchantTransferId()), notifyReqDTO.getPayTransferId());
        return success(true);
    }

}

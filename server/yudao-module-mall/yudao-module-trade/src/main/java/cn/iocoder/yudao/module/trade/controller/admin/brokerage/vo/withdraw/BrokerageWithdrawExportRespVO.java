package cn.iocoder.yudao.module.trade.controller.admin.brokerage.vo.withdraw;

import org.apache.fesod.sheet.annotation.ExcelProperty;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class BrokerageWithdrawExportRespVO {

    @ExcelProperty("提现单号")
    private Long id;

    @ExcelProperty("团长会员ID")
    private Long userId;

    @ExcelProperty("团长昵称")
    private String userNickname;

    @ExcelProperty("提现金额(分)")
    private Integer price;

    @ExcelProperty("手续费(分)")
    private Integer feePrice;

    @ExcelProperty("状态码")
    private String statusCode;

    @ExcelProperty("收款姓名")
    private String userName;

    @ExcelProperty("收款账号")
    private String userAccount;

    @ExcelProperty("审核人")
    private String auditor;

    @ExcelProperty("审核时间")
    private LocalDateTime auditTime;

    @ExcelProperty("结算批次号")
    private String settleBatchNo;

    @ExcelProperty("打款回执单号")
    private String settleReceiptNo;

    @ExcelProperty("结算人")
    private String settler;

    @ExcelProperty("结算时间")
    private LocalDateTime settleTime;

    @ExcelProperty("失败原因")
    private String settleFailReason;

    @ExcelProperty("申请时间")
    private LocalDateTime createTime;

}

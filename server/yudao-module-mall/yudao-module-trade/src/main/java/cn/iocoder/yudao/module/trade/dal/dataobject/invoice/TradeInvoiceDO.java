package cn.iocoder.yudao.module.trade.dal.dataobject.invoice;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 交易发票 DO
 */
@TableName("trade_invoice")
@KeySequence("trade_invoice_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TradeInvoiceDO extends BaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 用户编号
     */
    private Long userId;
    /**
     * 订单编号
     */
    private Long orderId;
    /**
     * 发票类型
     *
     * 枚举 {@link cn.iocoder.yudao.module.trade.enums.invoice.TradeInvoiceTypeEnum}
     */
    private Integer type;
    /**
     * 发票抬头
     */
    private String title;
    /**
     * 税号（企业发票）
     */
    private String taxNo;
    /**
     * 发票内容
     */
    private String content;
    /**
     * 开票金额，单位：分
     */
    private Integer amount;
    /**
     * 接收邮箱
     */
    private String email;
    /**
     * 联系手机
     */
    private String mobile;
    /**
     * 状态
     *
     * 枚举 {@link cn.iocoder.yudao.module.trade.enums.invoice.TradeInvoiceStatusEnum}
     */
    private Integer status;
    /**
     * 发票文件地址
     */
    private String fileUrl;
    /**
     * 备注
     */
    private String remark;
    /**
     * 审核时间
     */
    private LocalDateTime auditTime;

}

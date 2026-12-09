package cn.iocoder.yudao.module.trade.dal.dataobject.payreconcile;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 支付对账异常记录 DO（PRD V2 FR-014）
 */
@TableName("trade_pay_reconcile_exception")
@KeySequence("trade_pay_reconcile_exception_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TradePayReconcileExceptionDO extends BaseDO {

    /**
     * 处理状态：待处理
     */
    public static final Integer HANDLE_STATUS_PENDING = 0;
    /**
     * 处理状态：已核查处理
     */
    public static final Integer HANDLE_STATUS_RESOLVED = 1;
    /**
     * 处理状态：已忽略
     */
    public static final Integer HANDLE_STATUS_IGNORED = 2;

    /**
     * 异常类型：支付金额与订单实付金额不一致
     */
    public static final String EXCEPTION_TYPE_AMOUNT_MISMATCH = "AMOUNT_MISMATCH";
    /**
     * 异常类型：支付单编号不匹配
     */
    public static final String EXCEPTION_TYPE_PAY_ORDER_MISMATCH = "PAY_ORDER_MISMATCH";

    @TableId
    private Long id;

    /**
     * 交易订单编号
     */
    private Long orderId;

    /**
     * 交易订单流水号
     */
    private String orderNo;

    /**
     * 支付订单编号
     */
    private Long payOrderId;

    /**
     * 异常类型：AMOUNT_MISMATCH / PAY_ORDER_MISMATCH
     */
    private String exceptionType;

    /**
     * 交易订单实付金额（分）
     */
    private Integer orderPayPrice;

    /**
     * 支付渠道实收金额（分）
     */
    private Integer actualPayPrice;

    /**
     * 处理状态：0=待处理 1=已核查处理 2=已忽略
     */
    private Integer handleStatus;

    /**
     * 处理备注
     */
    private String handleRemark;

    /**
     * 处理人管理员编号
     */
    private Long handlerUserId;

    /**
     * 处理时间
     */
    private LocalDateTime handleTime;

    /**
     * 异常详情说明
     */
    private String detailMessage;

}

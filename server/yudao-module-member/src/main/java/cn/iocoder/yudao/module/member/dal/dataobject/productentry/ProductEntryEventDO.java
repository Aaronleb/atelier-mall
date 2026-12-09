package cn.iocoder.yudao.module.member.dal.dataobject.productentry;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 商品专属入口事件事实表 DO（V2 FR-091 / FR-092）
 * <p>
 * 每条事件保留发生当时的 spuId，修改入口目标商品后历史访问/注册/订单事实永不改变。
 */
@TableName("mall_product_entry_event")
@KeySequence("mall_product_entry_event_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductEntryEventDO extends TenantBaseDO {

    @TableId
    private Long id;

    /**
     * 专属入口编号
     */
    private Long entryId;

    /**
     * 入口渠道码快照
     */
    private String channelCode;

    /**
     * 事件发生时的目标商品 SPU 编号（历史事实不可覆盖）
     */
    private Long spuId;

    /**
     * 事件类型：VISIT / REGISTER / ORDER_PAID
     */
    private String eventType;

    /**
     * 访客匿名标识
     */
    private String visitorId;

    /**
     * 会员编号
     */
    private Long userId;

    /**
     * 关联订单编号（ORDER_PAID 事件）
     */
    private Long orderId;

    /**
     * 订单实付金额（分，ORDER_PAID 事件）
     */
    private Integer payPrice;

    /**
     * 识别状态：VALID / DISABLED / EXPIRED / SPU_OFF_SHELF
     */
    private String recognizeStatus;

    /**
     * 事件发生时间
     */
    private LocalDateTime eventTime;

}

package cn.iocoder.yudao.module.member.dal.dataobject.source;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 访客/会员来源访问日志 DO（V2 FR-021）
 */
@TableName("member_source_visit_log")
@KeySequence("member_source_visit_log_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemberSourceVisitLogDO extends TenantBaseDO {

    @TableId
    private Long id;

    /**
     * 访客匿名标识（注册前上下文追踪键）
     */
    private String visitorId;

    /**
     * 会员编号（注册后补关联）
     */
    private Long userId;

    /**
     * 识别到的来源编号
     */
    private Long sourceId;

    /**
     * 原始来源编码
     */
    private String sourceCode;

    /**
     * 入口类型：HOME / SHARE / ACTIVITY / QRCODE / PRODUCT_ENTRY / GENERAL
     */
    private String entryType;

    /**
     * 商品 SPU 编号（若从商品或商品专属入口进入）
     */
    private Long spuId;

    /**
     * 识别状态：RECOGNIZED / UNKNOWN_MISSING / UNKNOWN_INVALID / UNKNOWN_DISABLED
     */
    private String recognizeStatus;

    /**
     * 无法识别原因说明
     */
    private String unknownReason;

    /**
     * 会员关联状态：0 未关联（访客态） 1 已关联 2 关联异常
     */
    private Integer bindStatus;

    /**
     * 访问时间
     */
    private LocalDateTime visitTime;

    /**
     * 客户端 IP
     */
    private String ip;

    /**
     * 终端类型
     */
    private Integer terminal;

}

package cn.iocoder.yudao.module.promotion.dal.dataobject.diy;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 装修页面草稿保存与发布审计日志 DO（PRD FR-004）
 */
@TableName("promotion_diy_publish_log")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DiyPublishLogDO extends BaseDO {

    @TableId
    private Long id;

    /**
     * 装修页面编号
     */
    private Long pageId;

    /**
     * 装修页面名称
     */
    private String pageName;

    /**
     * 装修模板编号
     */
    private Long templateId;

    /**
     * 动作类型：DRAFT_SAVE（保存草稿）/ PUBLISH（发布上线）
     */
    private String actionType;

    /**
     * 操作人编号
     */
    private Long operatorId;

    /**
     * 操作人名称
     */
    private String operatorName;

    /**
     * 变更前摘要
     */
    private String beforeSummary;

    /**
     * 变更后摘要
     */
    private String afterSummary;

    /**
     * 发布前目标校验是否通过
     */
    private Boolean targetCheckPassed;

    /**
     * 目标校验明细
     */
    private String targetCheckDetail;

    /**
     * 发布状态：SUCCESS / FAILED
     */
    private String publishStatus;

    /**
     * 失败原因
     */
    private String failReason;

    /**
     * 本次操作后的线上版本号
     */
    private Integer publishedVersion;

}

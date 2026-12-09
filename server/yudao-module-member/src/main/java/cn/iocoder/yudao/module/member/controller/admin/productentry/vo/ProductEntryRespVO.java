package cn.iocoder.yudao.module.member.controller.admin.productentry.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 商品专属入口 Response VO（V2 FR-091）")
@Data
public class ProductEntryRespVO {

    private Long id;
    private String name;
    private String channelCode;
    private Long spuId;
    private String spuName;
    private Integer status;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String remark;
    private String changeHistoryJson;
    /**
     * 目标商品在架风险提示（true 表示目标商品已下架或不存在）
     */
    private Boolean spuOffShelfRisk;
    /**
     * 目标商品当前状态说明
     */
    private String spuStatusText;
    /**
     * 专属落地路径
     */
    private String entryPath;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

}

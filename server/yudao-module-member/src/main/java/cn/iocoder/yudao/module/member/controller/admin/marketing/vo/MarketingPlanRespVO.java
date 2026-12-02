package cn.iocoder.yudao.module.member.controller.admin.marketing.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - 营销计划 Response VO")
@Data
public class MarketingPlanRespVO {

    private Long id;
    private String name;
    private LocalDate planDate;
    private String theme;
    private String channel;
    private List<Long> targetTagIds;
    private List<Long> excludeTagIds;
    private List<String> targetTagNames;
    private String goods;
    private String benefit;
    private String owner;
    private Integer status;
    private String remark;
    private LocalDateTime createTime;

}

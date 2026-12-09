package cn.iocoder.yudao.module.member.controller.admin.source.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 来源访问日志分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class MemberSourceVisitLogPageReqVO extends PageParam {

    private Long userId;
    private String visitorId;
    private String sourceCode;
    private String entryType;
    private String recognizeStatus;

    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] visitTime;

}

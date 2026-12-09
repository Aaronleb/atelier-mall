package cn.iocoder.yudao.module.member.controller.admin.thirdpartysync.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 第三方资料同步日志分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class MemberThirdPartySyncPageReqVO extends PageParam {

    private Long userId;
    private String bizEvent;
    private String syncStatus;
    private Boolean retryable;

    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] lastSyncTime;

}

package cn.iocoder.yudao.module.system.controller.admin.v2audit.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - V2 运营与越权审计日志分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class MallV2AuditLogPageReqVO extends PageParam {

    @Schema(description = "事件类型：ACCESS_DENIED / CRITICAL_OP", example = "ACCESS_DENIED")
    private String eventType;

    @Schema(description = "用户编号", example = "1")
    private Long userId;

    @Schema(description = "用户名", example = "v2_order_aftersale")
    private String username;

    @Schema(description = "结果状态：DENIED / SUCCESS / FAILED", example = "DENIED")
    private String resultStatus;

    @Schema(description = "请求路径", example = "/admin-api/promotion/diy-page/publish")
    private String requestUrl;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}

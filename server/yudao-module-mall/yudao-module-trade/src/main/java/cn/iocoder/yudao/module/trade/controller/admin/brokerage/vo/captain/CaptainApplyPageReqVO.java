package cn.iocoder.yudao.module.trade.controller.admin.brokerage.vo.captain;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 团长申请分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class CaptainApplyPageReqVO extends PageParam {

    @Schema(description = "会员编号")
    private Long userId;

    @Schema(description = "状态：PENDING/APPROVED/REJECTED/DISABLED")
    private String applyStatus;

    @Schema(description = "真实姓名")
    private String realName;

    @Schema(description = "联系方式")
    private String contactInfo;

    @Schema(description = "申请时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}

package cn.iocoder.yudao.module.trade.controller.admin.brokerage.vo.captain;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 团长审核变更日志 Response VO")
@Data
public class CaptainApplyLogRespVO {

    private Long id;
    private Long applyId;
    private Long userId;
    private String beforeStatus;
    private String afterStatus;
    private String reason;
    private String operator;
    private LocalDateTime createTime;

}

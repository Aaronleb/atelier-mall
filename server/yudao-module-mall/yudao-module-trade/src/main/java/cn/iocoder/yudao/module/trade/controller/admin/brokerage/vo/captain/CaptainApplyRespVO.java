package cn.iocoder.yudao.module.trade.controller.admin.brokerage.vo.captain;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 团长申请 Response VO")
@Data
public class CaptainApplyRespVO {

    private Long id;
    private Long userId;
    private String userNickname;
    private String userMobile;
    private String applyStatus;
    private String statusName;
    private String realName;
    private String contactInfo;
    private String applyReason;
    private String agreementVersion;
    private String auditReason;
    private String auditor;
    private LocalDateTime auditTime;
    private Integer version;
    private LocalDateTime createTime;

}

package cn.iocoder.yudao.module.member.controller.admin.archive.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - 会员筛选结果 Response VO（PRD B05）")
@Data
public class MemberFilterRespVO {

    @Schema(description = "会员编号", example = "1")
    private Long id;
    @Schema(description = "昵称", example = "张三")
    private String nickname;
    @Schema(description = "手机号", example = "13800138000")
    private String mobile;
    @Schema(description = "来源名称", example = "12 月品鉴会")
    private String sourceName;
    @Schema(description = "注册时间")
    private LocalDateTime createTime;
    @Schema(description = "标签名称")
    private List<String> tagNames;

}

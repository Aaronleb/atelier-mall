package cn.iocoder.yudao.module.member.controller.admin.archive.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - 会员档案 Response VO（PRD B04）")
@Data
public class MemberArchiveRespVO {

    @Schema(description = "会员编号")
    private Long id;
    @Schema(description = "昵称")
    private String nickname;
    @Schema(description = "手机号")
    private String mobile;
    @Schema(description = "头像")
    private String avatar;
    @Schema(description = "注册时间")
    private LocalDateTime createTime;
    @Schema(description = "状态：0 正常 1 禁用")
    private Integer status;
    @Schema(description = "积分")
    private Integer point;
    @Schema(description = "来源名称")
    private String sourceName;
    @Schema(description = "来源类型")
    private Integer sourceType;
    @Schema(description = "标签列表")
    private List<Tag> tags;
    @Schema(description = "画像答案")
    private List<Answer> answers;
    @Schema(description = "跟进记录")
    private List<Follow> followList;

    @Data
    public static class Tag {
        private Long id;
        private String name;
        @Schema(description = "来源类型：1 自报 2 人工 3 订单行为 4 获客")
        private Integer sourceType;
    }

    @Data
    public static class Answer {
        private String question;
        private List<String> options;
    }

    @Data
    public static class Follow {
        private Long id;
        private String content;
        private String creator;
        private LocalDateTime createTime;
    }

}

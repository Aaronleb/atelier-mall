package cn.iocoder.yudao.module.member.controller.admin.profile.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Schema(description = "管理后台 - 画像题目 Response VO")
@Data
public class MemberProfileQuestionRespVO {

    private Long id;
    private String title;
    private Integer type;
    private Integer stage;
    private Integer sort;
    private Integer status;
    private List<Option> options;

    @Data
    public static class Option {
        private Long id;
        private String label;
        private Long tagId;
        private Integer sort;
        private Integer status;
    }

}

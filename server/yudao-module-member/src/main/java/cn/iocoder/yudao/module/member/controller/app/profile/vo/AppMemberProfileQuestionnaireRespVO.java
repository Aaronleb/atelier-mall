package cn.iocoder.yudao.module.member.controller.app.profile.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Schema(description = "用户 App - 画像问卷 Response VO")
@Data
public class AppMemberProfileQuestionnaireRespVO {

    @Schema(description = "题目列表")
    private List<Question> questions;
    @Schema(description = "已完成题数", example = "3")
    private Integer answeredCount;
    @Schema(description = "总题数", example = "10")
    private Integer totalCount;
    @Schema(description = "我的答案")
    private List<Answer> answers;

    @Data
    public static class Question {
        private Long id;
        private String title;
        @Schema(description = "1 单选 2 多选")
        private Integer type;
        @Schema(description = "1 核心 2 更多")
        private Integer stage;
        private List<Option> options;
    }

    @Data
    public static class Option {
        private Long id;
        private String label;
    }

    @Data
    public static class Answer {
        private Long questionId;
        private List<Long> optionIds;
    }

}

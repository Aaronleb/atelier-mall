package cn.iocoder.yudao.module.member.controller.admin.profile.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Schema(description = "管理后台 - 会员原始资料字段 Response VO（V2 FR-031）")
@Data
public class MemberProfileQuestionRespVO {

    private Long id;
    private String title;
    private Integer type;
    private Integer stage;
    private String purpose;
    private String collectEntry;
    private Boolean required;
    private Boolean allowThirdPartySync;
    private String thirdPartyFieldKey;
    private Integer fieldVersion;
    private Long answerCount;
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

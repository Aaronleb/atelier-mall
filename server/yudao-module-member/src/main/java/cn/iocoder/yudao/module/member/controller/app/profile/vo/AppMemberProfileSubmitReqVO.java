package cn.iocoder.yudao.module.member.controller.app.profile.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Schema(description = "用户 App - 提交画像答案 Request VO")
@Data
public class AppMemberProfileSubmitReqVO {

    @Schema(description = "答案列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "答案不能为空")
    private List<Item> answers;

    @Data
    public static class Item {
        @Schema(description = "题目编号", example = "1")
        private Long questionId;
        @Schema(description = "选项编号列表", example = "[1,2]")
        private List<Long> optionIds;
    }

}

package cn.iocoder.yudao.module.member.controller.admin.marketing.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Schema(description = "管理后台 - 营销计划导入结果")
@Data
@AllArgsConstructor
public class MarketingImportResultVO {

    @Schema(description = "成功条数", example = "3")
    private Integer successCount;
    @Schema(description = "错误行说明")
    private List<String> errors;

}

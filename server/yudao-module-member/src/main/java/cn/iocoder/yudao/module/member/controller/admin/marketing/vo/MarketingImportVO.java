package cn.iocoder.yudao.module.member.controller.admin.marketing.vo;

import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;

@Data
@ExcelIgnoreUnannotated
public class MarketingImportVO {

    @ExcelProperty("日期")
    private String planDate;
    @ExcelProperty("主题")
    private String theme;
    @ExcelProperty("目标标签")
    private String targetTags;
    @ExcelProperty("商品")
    private String goods;
    @ExcelProperty("权益")
    private String benefit;
    @ExcelProperty("负责人")
    private String owner;
    @ExcelProperty("触达方式")
    private String channel;

}

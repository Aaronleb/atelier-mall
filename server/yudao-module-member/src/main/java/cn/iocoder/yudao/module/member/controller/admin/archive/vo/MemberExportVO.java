package cn.iocoder.yudao.module.member.controller.admin.archive.vo;

import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;

import java.time.LocalDateTime;

@Data
@ExcelIgnoreUnannotated
public class MemberExportVO {

    @ExcelProperty("会员编号")
    private Long id;
    @ExcelProperty("昵称")
    private String nickname;
    @ExcelProperty("手机号")
    private String mobile;
    @ExcelProperty("来源")
    private String sourceName;
    @ExcelProperty("注册时间")
    private LocalDateTime createTime;
    @ExcelProperty("标签")
    private String tagNames;
    @ExcelProperty("画像答案")
    private String profileAnswers;

}

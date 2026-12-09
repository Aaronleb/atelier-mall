package cn.iocoder.yudao.module.member.controller.admin.user.vo;

import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@ExcelIgnoreUnannotated
public class MemberUserExportVO {

    @ExcelProperty("会员编号")
    private Long id;

    @ExcelProperty("昵称")
    private String nickname;

    @ExcelProperty("手机号")
    private String mobile;

    @ExcelProperty("邮箱")
    private String email;

    @ExcelProperty("状态")
    private String statusText;

    @ExcelProperty("首次来源")
    private String firstSourceName;

    @ExcelProperty("首次来源码")
    private String firstSourceCode;

    @ExcelProperty("最近来源")
    private String lastSourceName;

    @ExcelProperty("最近来源码")
    private String lastSourceCode;

    @ExcelProperty("无法识别原因")
    private String sourceUnknownReason;

    @ExcelProperty("积分")
    private Integer point;

    @ExcelProperty("注册时间")
    private LocalDateTime createTime;

}

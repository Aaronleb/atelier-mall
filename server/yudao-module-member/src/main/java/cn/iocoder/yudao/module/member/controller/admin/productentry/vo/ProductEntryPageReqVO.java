package cn.iocoder.yudao.module.member.controller.admin.productentry.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Schema(description = "管理后台 - 商品专属入口分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class ProductEntryPageReqVO extends PageParam {

    private String name;
    private String channelCode;
    private Long spuId;
    private Integer status;

}

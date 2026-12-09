package cn.iocoder.yudao.module.member.dal.dataobject.productentry;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 商品专属链接/二维码推广入口 DO（V2 FR-091）
 */
@TableName("mall_product_entry")
@KeySequence("mall_product_entry_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductEntryDO extends TenantBaseDO {

    @TableId
    private Long id;

    /**
     * 入口名称
     */
    private String name;

    /**
     * 唯一渠道码
     */
    private String channelCode;

    /**
     * 当前目标商品 SPU 编号
     */
    private Long spuId;

    /**
     * 目标商品名称快照
     */
    private String spuName;

    /**
     * 启停状态：0 启用 1 停用
     */
    private Integer status;

    /**
     * 有效期开始时间（可空）
     */
    private LocalDateTime startTime;

    /**
     * 有效期结束时间（可空）
     */
    private LocalDateTime endTime;

    /**
     * 备注说明
     */
    private String remark;

    /**
     * 目标商品变更历史 JSON 数组：[{oldSpuId, newSpuId, operatorId, changeTime, reason}]
     */
    private String changeHistoryJson;

}

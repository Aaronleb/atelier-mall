package cn.iocoder.yudao.module.trade.dal.dataobject.config;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 店铺配置 DO（PRD A20）
 */
@TableName("trade_shop_config")
@KeySequence("trade_shop_config_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TradeShopConfigDO extends BaseDO {

    @TableId
    private Long id;
    private Boolean splashEnabled;
    private String splashImage;
    private String splashStory;
    private String brandStory;
    /**
     * 搜索热词，逗号分隔
     */
    private String searchHotWords;
    private String kefuQrcode;
    private String kefuWecom;

}

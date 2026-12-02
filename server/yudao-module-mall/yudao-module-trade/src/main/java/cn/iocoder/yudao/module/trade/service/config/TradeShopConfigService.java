package cn.iocoder.yudao.module.trade.service.config;

import cn.iocoder.yudao.module.trade.controller.admin.config.vo.TradeShopConfigSaveReqVO;
import cn.iocoder.yudao.module.trade.dal.dataobject.config.TradeShopConfigDO;

/**
 * 店铺配置 Service 接口
 */
public interface TradeShopConfigService {

    /**
     * 获得店铺配置
     */
    TradeShopConfigDO getConfig();

    /**
     * 保存店铺配置
     */
    void saveConfig(TradeShopConfigSaveReqVO reqVO);

}

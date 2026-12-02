package cn.iocoder.yudao.module.trade.service.config;

import cn.iocoder.yudao.module.trade.controller.admin.config.vo.TradeShopConfigSaveReqVO;
import cn.iocoder.yudao.module.trade.dal.dataobject.config.TradeShopConfigDO;
import cn.iocoder.yudao.module.trade.dal.mysql.config.TradeShopConfigMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

/**
 * 店铺配置 Service 实现类
 */
@Service
@Validated
@Slf4j
public class TradeShopConfigServiceImpl implements TradeShopConfigService {

    @Resource
    private TradeShopConfigMapper tradeShopConfigMapper;

    @Override
    public TradeShopConfigDO getConfig() {
        TradeShopConfigDO config = tradeShopConfigMapper.selectOne();
        if (config == null) {
            config = TradeShopConfigDO.builder().splashEnabled(false)
                    .searchHotWords("威士忌,干红,礼盒,商务宴请,单一麦芽").build();
            tradeShopConfigMapper.insert(config);
        }
        return config;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveConfig(TradeShopConfigSaveReqVO reqVO) {
        TradeShopConfigDO config = tradeShopConfigMapper.selectOne();
        TradeShopConfigDO updateObj = TradeShopConfigDO.builder()
                .splashEnabled(reqVO.getSplashEnabled()).splashImage(reqVO.getSplashImage())
                .splashStory(reqVO.getSplashStory()).brandStory(reqVO.getBrandStory())
                .searchHotWords(reqVO.getSearchHotWords()).kefuQrcode(reqVO.getKefuQrcode())
                .kefuWecom(reqVO.getKefuWecom()).build();
        if (config == null) {
            tradeShopConfigMapper.insert(updateObj);
        } else {
            updateObj.setId(config.getId());
            tradeShopConfigMapper.updateById(updateObj);
        }
    }

}

package cn.iocoder.yudao.module.trade.controller.app.config;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.trade.controller.app.config.vo.AppShopConfigRespVO;
import cn.iocoder.yudao.module.trade.dal.dataobject.config.TradeShopConfigDO;
import cn.iocoder.yudao.module.trade.service.config.TradeShopConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "用户 App - 店铺配置")
@RestController
@RequestMapping("/trade/shop-config")
@Validated
public class AppTradeShopConfigController {

    @Resource
    private TradeShopConfigService tradeShopConfigService;

    @GetMapping("/get")
    @PermitAll
    @Operation(summary = "获得店铺配置（闪屏/品牌故事/热词/客服码）")
    public CommonResult<AppShopConfigRespVO> getConfig() {
        TradeShopConfigDO config = tradeShopConfigService.getConfig();
        return success(BeanUtils.toBean(config, AppShopConfigRespVO.class));
    }

}

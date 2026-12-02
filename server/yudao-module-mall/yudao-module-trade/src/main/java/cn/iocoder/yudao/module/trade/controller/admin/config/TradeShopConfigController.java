package cn.iocoder.yudao.module.trade.controller.admin.config;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.trade.controller.admin.config.vo.TradeShopConfigSaveReqVO;
import cn.iocoder.yudao.module.trade.dal.dataobject.config.TradeShopConfigDO;
import cn.iocoder.yudao.module.trade.service.config.TradeShopConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 店铺配置")
@RestController
@RequestMapping("/trade/shop-config")
@Validated
public class TradeShopConfigController {

    @Resource
    private TradeShopConfigService tradeShopConfigService;

    @GetMapping("/get")
    @Operation(summary = "获得店铺配置")
    @PreAuthorize("@ss.hasPermission('trade:shop-config:query')")
    public CommonResult<TradeShopConfigDO> getConfig() {
        return success(tradeShopConfigService.getConfig());
    }

    @PutMapping("/save")
    @Operation(summary = "保存店铺配置")
    @PreAuthorize("@ss.hasPermission('trade:shop-config:update')")
    public CommonResult<Boolean> saveConfig(@Valid @RequestBody TradeShopConfigSaveReqVO reqVO) {
        tradeShopConfigService.saveConfig(reqVO);
        return success(true);
    }

}

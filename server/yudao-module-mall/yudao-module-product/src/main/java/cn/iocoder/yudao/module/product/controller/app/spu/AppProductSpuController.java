package cn.iocoder.yudao.module.product.controller.app.spu;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.product.controller.app.spu.vo.AppProductSpuDetailRespVO;
import cn.iocoder.yudao.module.product.controller.app.spu.vo.AppProductSpuPageReqVO;
import cn.iocoder.yudao.module.product.controller.app.spu.vo.AppProductSpuRespVO;
import cn.iocoder.yudao.module.product.dal.dataobject.sku.ProductSkuDO;
import cn.iocoder.yudao.module.product.dal.dataobject.spu.ProductSpuDO;
import cn.iocoder.yudao.module.product.enums.spu.ProductSpuStatusEnum;
import cn.iocoder.yudao.module.product.service.history.ProductBrowseHistoryService;
import cn.iocoder.yudao.module.product.service.sku.ProductSkuService;
import cn.iocoder.yudao.module.product.service.spu.ProductSpuService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;
import static cn.iocoder.yudao.module.product.enums.ErrorCodeConstants.SPU_NOT_ENABLE;
import static cn.iocoder.yudao.module.product.enums.ErrorCodeConstants.SPU_NOT_EXISTS;

@Tag(name = "用户 APP - 商品 SPU")
@RestController
@RequestMapping("/product/spu")
@Validated
public class AppProductSpuController {

    private static final Set<String> WINE_ATTR_LABELS = Set.of(
            "风味", "口感", "香型", "产区", "产地", "年份", "酒精度", "度数", "容量", "净含量", "配料", "原料", "饮用建议", "类型"
    );

    @Resource
    private ProductSpuService productSpuService;
    @Resource
    private ProductSkuService productSkuService;
    @Resource
    private ProductBrowseHistoryService productBrowseHistoryService;

    @GetMapping("/list-by-ids")
    @Operation(summary = "获得商品 SPU 列表")
    @Parameter(name = "ids", description = "编号列表", required = true)
    @PermitAll
    public CommonResult<List<AppProductSpuRespVO>> getSpuList(@RequestParam("ids") Set<Long> ids) {
        List<ProductSpuDO> list = productSpuService.getSpuList(ids);
        if (CollUtil.isEmpty(list)) {
            return success(Collections.emptyList());
        }
        // V2：过滤已下架或不存在商品，防止入口泄漏
        list = list.stream()
                .filter(spu -> spu != null && ProductSpuStatusEnum.isEnable(spu.getStatus()))
                .collect(Collectors.toList());
        if (CollUtil.isEmpty(list)) {
            return success(Collections.emptyList());
        }

        // 拼接返回，填充真实库存与售罄标志
        list.forEach(spu -> spu.setSalesCount(spu.getSalesCount() + spu.getVirtualSalesCount()));
        List<AppProductSpuRespVO> voList = BeanUtils.toBean(list, AppProductSpuRespVO.class);
        voList.forEach(vo -> vo.setSoldOut(vo.getStock() == null || vo.getStock() <= 0));
        return success(voList);
    }

    @GetMapping("/page")
    @Operation(summary = "获得商品 SPU 分页")
    @PermitAll
    public CommonResult<PageResult<AppProductSpuRespVO>> getSpuPage(@Valid AppProductSpuPageReqVO pageVO) {
        PageResult<ProductSpuDO> pageResult = productSpuService.getSpuPage(pageVO);
        if (CollUtil.isEmpty(pageResult.getList())) {
            return success(PageResult.empty(pageResult.getTotal()));
        }

        // 拼接返回，填充真实售罄标志
        pageResult.getList().forEach(spu -> spu.setSalesCount(spu.getSalesCount() + spu.getVirtualSalesCount()));
        PageResult<AppProductSpuRespVO> voPageResult = BeanUtils.toBean(pageResult, AppProductSpuRespVO.class);
        voPageResult.getList().forEach(vo -> vo.setSoldOut(vo.getStock() == null || vo.getStock() <= 0));
        return success(voPageResult);
    }

    @GetMapping("/get-detail")
    @Operation(summary = "获得商品 SPU 明细")
    @Parameter(name = "id", description = "编号", required = true)
    @PermitAll
    public CommonResult<AppProductSpuDetailRespVO> getSpuDetail(@RequestParam("id") Long id) {
        // 获得商品 SPU
        ProductSpuDO spu = productSpuService.getSpu(id);
        if (spu == null) {
            throw exception(SPU_NOT_EXISTS);
        }
        if (!ProductSpuStatusEnum.isEnable(spu.getStatus())) {
            throw exception(SPU_NOT_ENABLE, spu.getName());
        }
        // 获得商品 SKU
        List<ProductSkuDO> skus = productSkuService.getSkuListBySpuId(spu.getId());

        // 增加浏览量
        productSpuService.updateBrowseCount(id, 1);
        // 保存浏览记录（访客不强制登录，未登录时 getLoginUserId 为 null 由 service 内部忽略）
        Long loginUserId = getLoginUserId();
        if (loginUserId != null) {
            productBrowseHistoryService.createBrowseHistory(loginUserId, id);
        }

        // 拼接返回
        spu.setSalesCount(spu.getSalesCount() + spu.getVirtualSalesCount());
        List<AppProductSpuDetailRespVO.Sku> skuVOList = BeanUtils.toBean(skus, AppProductSpuDetailRespVO.Sku.class);
        AppProductSpuDetailRespVO spuVO = BeanUtils.toBean(spu, AppProductSpuDetailRespVO.class)
                .setSoldOut(spu.getStock() == null || spu.getStock() <= 0)
                .setSkus(skuVOList)
                .setWineAttributes(extractRealWineAttributes(skuVOList));
        return success(spuVO);
    }

    /**
     * 仅从真实 SKU 属性提取酒类规格/风味/产区信息，无真实数据时返回空列表，绝不虚构评分或年份。
     */
    private List<AppProductSpuDetailRespVO.WineAttribute> extractRealWineAttributes(List<AppProductSpuDetailRespVO.Sku> skus) {
        if (CollUtil.isEmpty(skus)) {
            return Collections.emptyList();
        }
        Map<String, LinkedHashSet<String>> attrMap = new LinkedHashMap<>();
        for (AppProductSpuDetailRespVO.Sku sku : skus) {
            if (CollUtil.isEmpty(sku.getProperties())) {
                continue;
            }
            sku.getProperties().forEach(prop -> {
                if (prop == null || StrUtil.isBlank(prop.getPropertyName()) || StrUtil.isBlank(prop.getValueName())) {
                    return;
                }
                String name = prop.getPropertyName().trim();
                String val = prop.getValueName().trim();
                if (WINE_ATTR_LABELS.stream().anyMatch(name::contains)) {
                    attrMap.computeIfAbsent(name, k -> new LinkedHashSet<>()).add(val);
                }
            });
        }
        if (attrMap.isEmpty()) {
            return Collections.emptyList();
        }
        List<AppProductSpuDetailRespVO.WineAttribute> result = new ArrayList<>(attrMap.size());
        attrMap.forEach((k, values) -> result.add(new AppProductSpuDetailRespVO.WineAttribute()
                .setLabel(k)
                .setValue(String.join(" / ", values))));
        return result;
    }

}

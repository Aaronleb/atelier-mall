package cn.iocoder.yudao.module.trade.controller.admin.cart;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.member.api.user.MemberUserApi;
import cn.iocoder.yudao.module.member.api.user.dto.MemberUserRespDTO;
import cn.iocoder.yudao.module.product.api.property.dto.ProductPropertyValueDetailRespDTO;
import cn.iocoder.yudao.module.product.api.sku.ProductSkuApi;
import cn.iocoder.yudao.module.product.api.sku.dto.ProductSkuRespDTO;
import cn.iocoder.yudao.module.product.api.spu.ProductSpuApi;
import cn.iocoder.yudao.module.product.api.spu.dto.ProductSpuRespDTO;
import cn.iocoder.yudao.module.trade.controller.admin.cart.vo.TradeCartPageReqVO;
import cn.iocoder.yudao.module.trade.controller.admin.cart.vo.TradeCartRespVO;
import cn.iocoder.yudao.module.trade.dal.dataobject.cart.CartDO;
import cn.iocoder.yudao.module.trade.dal.mysql.cart.CartMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertSet;

@Tag(name = "管理后台 - 购物车查询")
@RestController
@RequestMapping("/trade/cart")
@Validated
public class TradeCartController {

    @Resource
    private CartMapper cartMapper;
    @Resource
    private ProductSpuApi productSpuApi;
    @Resource
    private ProductSkuApi productSkuApi;
    @Resource
    private MemberUserApi memberUserApi;

    @GetMapping("/page")
    @Operation(summary = "获得购物车分页（只读查询）")
    @PreAuthorize("@ss.hasPermission('trade:cart:query')")
    public CommonResult<PageResult<TradeCartRespVO>> getCartPage(@Valid TradeCartPageReqVO reqVO) {
        PageResult<CartDO> pageResult = cartMapper.selectPage(reqVO);
        if (pageResult.getList().isEmpty()) {
            return success(PageResult.empty(pageResult.getTotal()));
        }
        Map<Long, ProductSpuRespDTO> spuMap = productSpuApi.getSpuMap(
                convertSet(pageResult.getList(), CartDO::getSpuId));
        Map<Long, ProductSkuRespDTO> skuMap = productSkuApi.getSkuMap(
                convertSet(pageResult.getList(), CartDO::getSkuId));
        Map<Long, MemberUserRespDTO> userMap = memberUserApi.getUserMap(
                convertSet(pageResult.getList(), CartDO::getUserId));
        List<TradeCartRespVO> list = pageResult.getList().stream().map(cart -> {
            TradeCartRespVO vo = new TradeCartRespVO();
            vo.setId(cart.getId());
            vo.setUserId(cart.getUserId());
            vo.setSpuId(cart.getSpuId());
            vo.setSkuId(cart.getSkuId());
            vo.setCount(cart.getCount());
            vo.setSelected(cart.getSelected());
            vo.setCreateTime(cart.getCreateTime());
            MemberUserRespDTO user = userMap.get(cart.getUserId());
            vo.setUserNickname(user != null ? user.getNickname() : null);
            ProductSpuRespDTO spu = spuMap.get(cart.getSpuId());
            vo.setSpuName(spu != null ? spu.getName() : null);
            ProductSkuRespDTO sku = skuMap.get(cart.getSkuId());
            if (sku != null && sku.getProperties() != null) {
                vo.setSkuProperties(sku.getProperties().stream()
                        .map(ProductPropertyValueDetailRespDTO::getValueName)
                        .collect(Collectors.toList()));
            } else {
                vo.setSkuProperties(Collections.emptyList());
            }
            return vo;
        }).collect(Collectors.toList());
        return success(new PageResult<>(list, pageResult.getTotal()));
    }

}

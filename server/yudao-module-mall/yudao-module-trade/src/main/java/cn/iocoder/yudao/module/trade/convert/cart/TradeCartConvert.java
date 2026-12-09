package cn.iocoder.yudao.module.trade.convert.cart;

import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.product.api.sku.dto.ProductSkuRespDTO;
import cn.iocoder.yudao.module.product.api.spu.dto.ProductSpuRespDTO;
import cn.iocoder.yudao.module.product.enums.spu.ProductSpuStatusEnum;
import cn.iocoder.yudao.module.trade.controller.app.base.sku.AppProductSkuBaseRespVO;
import cn.iocoder.yudao.module.trade.controller.app.base.spu.AppProductSpuBaseRespVO;
import cn.iocoder.yudao.module.trade.controller.app.cart.vo.AppCartListRespVO;
import cn.iocoder.yudao.module.trade.dal.dataobject.cart.CartDO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertMap;

@Mapper
public interface TradeCartConvert {

    TradeCartConvert INSTANCE = Mappers.getMapper(TradeCartConvert.class);

    default AppCartListRespVO convertList(List<CartDO> carts,
                                          List<ProductSpuRespDTO> spus, List<ProductSkuRespDTO> skus) {
        Map<Long, ProductSpuRespDTO> spuMap = convertMap(spus, ProductSpuRespDTO::getId);
        Map<Long, ProductSkuRespDTO> skuMap = convertMap(skus, ProductSkuRespDTO::getId);
        // 遍历，开始转换
        List<AppCartListRespVO.Cart> validList = new ArrayList<>(carts.size());
        List<AppCartListRespVO.Cart> invalidList = new ArrayList<>();
        carts.forEach(cart -> {
            AppCartListRespVO.Cart cartVO = new AppCartListRespVO.Cart();
            cartVO.setId(cart.getId()).setCount(cart.getCount()).setSelected(cart.getSelected());
            ProductSpuRespDTO spu = spuMap.get(cart.getSpuId());
            ProductSkuRespDTO sku = skuMap.get(cart.getSkuId());
            cartVO.setSpu(BeanUtils.toBean(spu, AppProductSpuBaseRespVO.class))
                    .setSku(BeanUtils.toBean(sku, AppProductSkuBaseRespVO.class));
            // 如果 SPU 不存在、下架、SKU 失效或无库存，归入 invalidList 并明确标识失效原因（不阻塞有效商品结算）
            if (spu == null) {
                cartVO.setStockEnough(false).setInvalidReason("商品不存在或已删除");
                invalidList.add(cartVO);
            } else if (!ProductSpuStatusEnum.isEnable(spu.getStatus())) {
                cartVO.setStockEnough(false).setInvalidReason("商品已下架");
                invalidList.add(cartVO);
            } else if (sku == null) {
                cartVO.setStockEnough(false).setInvalidReason("所选规格已失效，请重新选择");
                invalidList.add(cartVO);
            } else if (spu.getStock() == null || spu.getStock() <= 0 || sku.getStock() == null || sku.getStock() <= 0) {
                cartVO.setStockEnough(false).setInvalidReason("商品已售罄");
                invalidList.add(cartVO);
            } else if (cart.getCount() != null && cart.getCount() > sku.getStock()) {
                cartVO.setStockEnough(false).setInvalidReason("库存不足，当前最多可购 " + sku.getStock() + " 件");
                validList.add(cartVO);
            } else {
                cartVO.setStockEnough(true).setInvalidReason(null);
                validList.add(cartVO);
            }
        });
        return new AppCartListRespVO().setValidList(validList).setInvalidList(invalidList);
    }

}

package cn.iocoder.yudao.module.member.dal.mysql.productentry;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.member.controller.admin.productentry.vo.ProductEntryPageReqVO;
import cn.iocoder.yudao.module.member.dal.dataobject.productentry.ProductEntryDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ProductEntryMapper extends BaseMapperX<ProductEntryDO> {

    default ProductEntryDO selectByChannelCode(String channelCode) {
        return selectOne(ProductEntryDO::getChannelCode, channelCode);
    }

    default PageResult<ProductEntryDO> selectPage(ProductEntryPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ProductEntryDO>()
                .likeIfPresent(ProductEntryDO::getName, reqVO.getName())
                .eqIfPresent(ProductEntryDO::getChannelCode, reqVO.getChannelCode())
                .eqIfPresent(ProductEntryDO::getSpuId, reqVO.getSpuId())
                .eqIfPresent(ProductEntryDO::getStatus, reqVO.getStatus())
                .orderByDesc(ProductEntryDO::getId));
    }

}

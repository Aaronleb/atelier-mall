package cn.iocoder.yudao.module.promotion.dal.mysql.coupon;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.promotion.dal.dataobject.coupon.CouponShareDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CouponShareMapper extends BaseMapperX<CouponShareDO> {

    default CouponShareDO selectByToken(String token) {
        return selectOne(CouponShareDO::getToken, token);
    }

}

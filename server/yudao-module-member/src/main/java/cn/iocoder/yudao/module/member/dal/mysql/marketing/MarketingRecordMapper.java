package cn.iocoder.yudao.module.member.dal.mysql.marketing;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.member.controller.admin.marketing.vo.MarketingRecordPageReqVO;
import cn.iocoder.yudao.module.member.dal.dataobject.marketing.MarketingRecordDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface MarketingRecordMapper extends BaseMapperX<MarketingRecordDO> {

    default PageResult<MarketingRecordDO> selectPage(MarketingRecordPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<MarketingRecordDO>()
                .eqIfPresent(MarketingRecordDO::getPlanId, reqVO.getPlanId())
                .orderByDesc(MarketingRecordDO::getId));
    }

}

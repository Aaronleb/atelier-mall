package cn.iocoder.yudao.module.member.dal.mysql.marketing;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.member.controller.admin.marketing.vo.MarketingPlanPageReqVO;
import cn.iocoder.yudao.module.member.dal.dataobject.marketing.MarketingPlanDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface MarketingPlanMapper extends BaseMapperX<MarketingPlanDO> {

    default PageResult<MarketingPlanDO> selectPage(MarketingPlanPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<MarketingPlanDO>()
                .likeIfPresent(MarketingPlanDO::getName, reqVO.getName())
                .eqIfPresent(MarketingPlanDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(MarketingPlanDO::getPlanDate, reqVO.getPlanDate())
                .orderByAsc(MarketingPlanDO::getPlanDate));
    }

    default MarketingPlanDO selectByDateAndName(java.time.LocalDate date, String name) {
        return selectOne(new LambdaQueryWrapperX<MarketingPlanDO>()
                .eq(MarketingPlanDO::getPlanDate, date)
                .eq(MarketingPlanDO::getName, name));
    }

}

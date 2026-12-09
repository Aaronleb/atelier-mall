package cn.iocoder.yudao.module.promotion.dal.mysql.diy;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.promotion.controller.admin.diy.vo.page.DiyPublishLogPageReqVO;
import cn.iocoder.yudao.module.promotion.dal.dataobject.diy.DiyPublishLogDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 装修页面发布审计日志 Mapper
 */
@Mapper
public interface DiyPublishLogMapper extends BaseMapperX<DiyPublishLogDO> {

    default PageResult<DiyPublishLogDO> selectPage(DiyPublishLogPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<DiyPublishLogDO>()
                .eqIfPresent(DiyPublishLogDO::getPageId, reqVO.getPageId())
                .eqIfPresent(DiyPublishLogDO::getActionType, reqVO.getActionType())
                .eqIfPresent(DiyPublishLogDO::getPublishStatus, reqVO.getPublishStatus())
                .likeIfPresent(DiyPublishLogDO::getOperatorName, reqVO.getOperatorName())
                .orderByDesc(DiyPublishLogDO::getId));
    }

}

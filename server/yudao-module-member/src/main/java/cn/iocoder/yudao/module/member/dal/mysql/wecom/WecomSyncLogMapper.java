package cn.iocoder.yudao.module.member.dal.mysql.wecom;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.member.controller.admin.wecom.vo.WecomSyncLogPageReqVO;
import cn.iocoder.yudao.module.member.dal.dataobject.wecom.WecomSyncLogDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface WecomSyncLogMapper extends BaseMapperX<WecomSyncLogDO> {

    default PageResult<WecomSyncLogDO> selectPage(WecomSyncLogPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<WecomSyncLogDO>()
                .eqIfPresent(WecomSyncLogDO::getUserId, reqVO.getUserId())
                .eqIfPresent(WecomSyncLogDO::getStatus, reqVO.getStatus())
                .orderByDesc(WecomSyncLogDO::getId));
    }

}

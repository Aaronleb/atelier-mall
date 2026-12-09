package cn.iocoder.yudao.module.system.dal.mysql.v2audit;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.controller.admin.v2audit.vo.MallV2AuditLogPageReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.v2audit.MallV2AuditLogDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * V2 运营与越权审计日志 Mapper
 */
@Mapper
public interface MallV2AuditLogMapper extends BaseMapperX<MallV2AuditLogDO> {

    default PageResult<MallV2AuditLogDO> selectPage(MallV2AuditLogPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<MallV2AuditLogDO>()
                .eqIfPresent(MallV2AuditLogDO::getEventType, reqVO.getEventType())
                .eqIfPresent(MallV2AuditLogDO::getUserId, reqVO.getUserId())
                .likeIfPresent(MallV2AuditLogDO::getUsername, reqVO.getUsername())
                .eqIfPresent(MallV2AuditLogDO::getResultStatus, reqVO.getResultStatus())
                .likeIfPresent(MallV2AuditLogDO::getRequestUrl, reqVO.getRequestUrl())
                .betweenIfPresent(MallV2AuditLogDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(MallV2AuditLogDO::getId));
    }

}

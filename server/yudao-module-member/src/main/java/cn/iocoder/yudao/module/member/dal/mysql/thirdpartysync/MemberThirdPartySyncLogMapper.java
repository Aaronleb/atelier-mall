package cn.iocoder.yudao.module.member.dal.mysql.thirdpartysync;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.member.controller.admin.thirdpartysync.vo.MemberThirdPartySyncPageReqVO;
import cn.iocoder.yudao.module.member.dal.dataobject.thirdpartysync.MemberThirdPartySyncLogDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface MemberThirdPartySyncLogMapper extends BaseMapperX<MemberThirdPartySyncLogDO> {

    default MemberThirdPartySyncLogDO selectByIdempotentKey(String idempotentKey) {
        return selectOne(MemberThirdPartySyncLogDO::getIdempotentKey, idempotentKey);
    }

    default PageResult<MemberThirdPartySyncLogDO> selectPage(MemberThirdPartySyncPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<MemberThirdPartySyncLogDO>()
                .eqIfPresent(MemberThirdPartySyncLogDO::getUserId, reqVO.getUserId())
                .eqIfPresent(MemberThirdPartySyncLogDO::getBizEvent, reqVO.getBizEvent())
                .eqIfPresent(MemberThirdPartySyncLogDO::getSyncStatus, reqVO.getSyncStatus())
                .eqIfPresent(MemberThirdPartySyncLogDO::getRetryable, reqVO.getRetryable())
                .betweenIfPresent(MemberThirdPartySyncLogDO::getLastSyncTime, reqVO.getLastSyncTime())
                .orderByDesc(MemberThirdPartySyncLogDO::getId));
    }

}

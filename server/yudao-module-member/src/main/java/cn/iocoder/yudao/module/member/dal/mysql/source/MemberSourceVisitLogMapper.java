package cn.iocoder.yudao.module.member.dal.mysql.source;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.member.controller.admin.source.vo.MemberSourceVisitLogPageReqVO;
import cn.iocoder.yudao.module.member.dal.dataobject.source.MemberSourceVisitLogDO;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface MemberSourceVisitLogMapper extends BaseMapperX<MemberSourceVisitLogDO> {

    default List<MemberSourceVisitLogDO> selectUnboundByVisitorId(String visitorId) {
        return selectList(new LambdaQueryWrapperX<MemberSourceVisitLogDO>()
                .eq(MemberSourceVisitLogDO::getVisitorId, visitorId)
                .isNull(MemberSourceVisitLogDO::getUserId)
                .orderByAsc(MemberSourceVisitLogDO::getVisitTime)
                .orderByAsc(MemberSourceVisitLogDO::getId));
    }

    default List<MemberSourceVisitLogDO> selectUnboundByIpSince(String ip, LocalDateTime since) {
        return selectList(new LambdaQueryWrapperX<MemberSourceVisitLogDO>()
                .eq(MemberSourceVisitLogDO::getIp, ip)
                .isNull(MemberSourceVisitLogDO::getUserId)
                .ge(MemberSourceVisitLogDO::getVisitTime, since)
                .orderByAsc(MemberSourceVisitLogDO::getVisitTime)
                .orderByAsc(MemberSourceVisitLogDO::getId));
    }

    default List<MemberSourceVisitLogDO> selectListByUserId(Long userId) {
        return selectList(new LambdaQueryWrapperX<MemberSourceVisitLogDO>()
                .eq(MemberSourceVisitLogDO::getUserId, userId)
                .orderByDesc(MemberSourceVisitLogDO::getVisitTime)
                .orderByDesc(MemberSourceVisitLogDO::getId));
    }

    default MemberSourceVisitLogDO selectLatestProductEntryByUserIdAndSpuId(Long userId, Long spuId) {
        return selectOne(new LambdaQueryWrapperX<MemberSourceVisitLogDO>()
                .eq(MemberSourceVisitLogDO::getUserId, userId)
                .eq(MemberSourceVisitLogDO::getSpuId, spuId)
                .eq(MemberSourceVisitLogDO::getEntryType, "PRODUCT_ENTRY")
                .orderByDesc(MemberSourceVisitLogDO::getVisitTime)
                .orderByDesc(MemberSourceVisitLogDO::getId)
                .last("LIMIT 1"));
    }

    default PageResult<MemberSourceVisitLogDO> selectPage(MemberSourceVisitLogPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<MemberSourceVisitLogDO>()
                .eqIfPresent(MemberSourceVisitLogDO::getUserId, reqVO.getUserId())
                .eqIfPresent(MemberSourceVisitLogDO::getVisitorId, reqVO.getVisitorId())
                .eqIfPresent(MemberSourceVisitLogDO::getSourceCode, reqVO.getSourceCode())
                .eqIfPresent(MemberSourceVisitLogDO::getEntryType, reqVO.getEntryType())
                .eqIfPresent(MemberSourceVisitLogDO::getRecognizeStatus, reqVO.getRecognizeStatus())
                .betweenIfPresent(MemberSourceVisitLogDO::getVisitTime, reqVO.getVisitTime())
                .orderByDesc(MemberSourceVisitLogDO::getVisitTime)
                .orderByDesc(MemberSourceVisitLogDO::getId));
    }

}

package cn.iocoder.yudao.module.member.dal.mysql.point;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.member.controller.admin.point.vo.recrod.MemberPointRecordPageReqVO;
import cn.iocoder.yudao.module.member.controller.app.point.vo.AppMemberPointRecordPageReqVO;
import cn.iocoder.yudao.module.member.dal.dataobject.point.MemberPointRecordDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 用户积分记录 Mapper
 *
 * @author QingX
 */
@Mapper
public interface MemberPointRecordMapper extends BaseMapperX<MemberPointRecordDO> {

    default PageResult<MemberPointRecordDO> selectPage(MemberPointRecordPageReqVO reqVO, Set<Long> userIds) {
        return selectPage(reqVO, new LambdaQueryWrapperX<MemberPointRecordDO>()
                .inIfPresent(MemberPointRecordDO::getUserId, userIds)
                .eqIfPresent(MemberPointRecordDO::getUserId, reqVO.getUserId())
                .eqIfPresent(MemberPointRecordDO::getBizType, reqVO.getBizType())
                .likeIfPresent(MemberPointRecordDO::getTitle, reqVO.getTitle())
                .eqIfPresent(MemberPointRecordDO::getBizId, reqVO.getBizId())
                .betweenIfPresent(MemberPointRecordDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(MemberPointRecordDO::getId));
    }

    default PageResult<MemberPointRecordDO> selectPage(Long userId, AppMemberPointRecordPageReqVO pageReqVO) {
        return selectPage(pageReqVO, new LambdaQueryWrapperX<MemberPointRecordDO>()
                .eq(MemberPointRecordDO::getUserId, userId)
                .betweenIfPresent(MemberPointRecordDO::getCreateTime, pageReqVO.getCreateTime())
                .gt(Boolean.TRUE.equals(pageReqVO.getAddStatus()),
                        MemberPointRecordDO::getPoint, 0)
                .lt(Boolean.FALSE.equals(pageReqVO.getAddStatus()),
                        MemberPointRecordDO::getPoint, 0)
                .orderByDesc(MemberPointRecordDO::getId));
    }

    default MemberPointRecordDO selectByIdempotentKey(String idempotentKey) {
        return selectOne(MemberPointRecordDO::getIdempotentKey, idempotentKey);
    }

    default MemberPointRecordDO selectByUserIdAndBiz(Long userId, Integer bizType, String bizId) {
        return selectOne(new LambdaQueryWrapperX<MemberPointRecordDO>()
                .eq(MemberPointRecordDO::getUserId, userId)
                .eq(MemberPointRecordDO::getBizType, bizType)
                .eq(MemberPointRecordDO::getBizId, bizId)
                .last("LIMIT 1"));
    }

    default Long selectCountByUserIdAndBizTypeAndPrefix(Long userId, Integer bizType, String bizIdPrefix) {
        return selectCount(new LambdaQueryWrapperX<MemberPointRecordDO>()
                .eq(MemberPointRecordDO::getUserId, userId)
                .eq(MemberPointRecordDO::getBizType, bizType)
                .likeRight(MemberPointRecordDO::getBizId, bizIdPrefix));
    }

    /**
     * 按会员聚合积分流水总和，用于对账核查（与 member_user.point 比对）
     */
    @Select("<script>" +
            "SELECT user_id AS userId, COALESCE(SUM(point), 0) AS sumPoint " +
            "FROM member_point_record " +
            "WHERE deleted = 0 " +
            "<if test='userId != null'> AND user_id = #{userId} </if>" +
            "GROUP BY user_id" +
            "</script>")
    List<Map<String, Object>> selectSumPointGroupByUser(@Param("userId") Long userId);

}

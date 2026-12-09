package cn.iocoder.yudao.module.member.dal.mysql.point;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.member.dal.dataobject.point.MemberPointRewardRuleDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 会员积分奖励规则 Mapper（FR-040）
 */
@Mapper
public interface MemberPointRewardRuleMapper extends BaseMapperX<MemberPointRewardRuleDO> {

    default MemberPointRewardRuleDO selectBySceneCode(String sceneCode) {
        return selectOne(MemberPointRewardRuleDO::getSceneCode, sceneCode);
    }

    default PageResult<MemberPointRewardRuleDO> selectPage(PageParam pageParam, String sceneCode,
                                                           String sceneName, Integer status) {
        return selectPage(pageParam, new LambdaQueryWrapperX<MemberPointRewardRuleDO>()
                .likeIfPresent(MemberPointRewardRuleDO::getSceneCode, sceneCode)
                .likeIfPresent(MemberPointRewardRuleDO::getSceneName, sceneName)
                .eqIfPresent(MemberPointRewardRuleDO::getStatus, status)
                .orderByDesc(MemberPointRewardRuleDO::getId));
    }

    default List<MemberPointRewardRuleDO> selectEnabledList() {
        return selectList(new LambdaQueryWrapperX<MemberPointRewardRuleDO>()
                .eq(MemberPointRewardRuleDO::getStatus, 0)
                .orderByAsc(MemberPointRewardRuleDO::getId));
    }

}

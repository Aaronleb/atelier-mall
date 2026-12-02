package cn.iocoder.yudao.module.member.dal.mysql.tag;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.member.dal.dataobject.tag.MemberUserTagDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface MemberUserTagMapper extends BaseMapperX<MemberUserTagDO> {

    default List<MemberUserTagDO> selectListByUserId(Long userId) {
        return selectList(new LambdaQueryWrapperX<MemberUserTagDO>()
                .eq(MemberUserTagDO::getUserId, userId));
    }

    default MemberUserTagDO selectByUserIdAndTagId(Long userId, Long tagId) {
        return selectOne(new LambdaQueryWrapperX<MemberUserTagDO>()
                .eq(MemberUserTagDO::getUserId, userId)
                .eq(MemberUserTagDO::getTagId, tagId));
    }

    /**
     * 恢复（取消软删除）已存在的标签关联，避免唯一键冲突
     */
    @Update("UPDATE member_user_tag SET deleted = 0, update_time = NOW() " +
            "WHERE user_id = #{userId} AND tag_id = #{tagId} AND deleted = 1")
    int restoreTag(@Param("userId") Long userId, @Param("tagId") Long tagId);

    default int deleteByUserIdAndTagIds(Long userId, List<Long> tagIds) {
        if (tagIds == null || tagIds.isEmpty()) {
            return 0;
        }
        return delete(new LambdaQueryWrapperX<MemberUserTagDO>()
                .eq(MemberUserTagDO::getUserId, userId)
                .in(MemberUserTagDO::getTagId, tagIds));
    }

}

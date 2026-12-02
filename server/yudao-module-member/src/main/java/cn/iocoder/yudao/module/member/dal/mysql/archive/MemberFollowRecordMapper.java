package cn.iocoder.yudao.module.member.dal.mysql.archive;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.member.dal.dataobject.archive.MemberFollowRecordDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface MemberFollowRecordMapper extends BaseMapperX<MemberFollowRecordDO> {

    default List<MemberFollowRecordDO> selectListByUserId(Long userId) {
        return selectList(new LambdaQueryWrapperX<MemberFollowRecordDO>()
                .eq(MemberFollowRecordDO::getUserId, userId)
                .orderByDesc(MemberFollowRecordDO::getId));
    }

}

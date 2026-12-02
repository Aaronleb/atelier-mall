package cn.iocoder.yudao.module.member.dal.mysql.wecom;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.member.controller.admin.wecom.vo.WecomContactPageReqVO;
import cn.iocoder.yudao.module.member.dal.dataobject.wecom.WecomContactDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface WecomContactMapper extends BaseMapperX<WecomContactDO> {

    default WecomContactDO selectByUserId(Long userId) {
        return selectOne(WecomContactDO::getUserId, userId);
    }

    default PageResult<WecomContactDO> selectPage(WecomContactPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<WecomContactDO>()
                .eqIfPresent(WecomContactDO::getUserId, reqVO.getUserId())
                .eqIfPresent(WecomContactDO::getStatus, reqVO.getStatus())
                .orderByDesc(WecomContactDO::getId));
    }

}

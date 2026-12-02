package cn.iocoder.yudao.module.member.service.archive;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.member.controller.admin.archive.vo.*;
import cn.iocoder.yudao.module.member.dal.dataobject.archive.MemberFollowRecordDO;

import java.util.List;

/**
 * 会员档案 Service 接口（PRD B03/B04/B05）
 */
public interface MemberArchiveService {

    /**
     * 人工打标
     */
    void assignTags(Long userId, List<Long> tagIds);

    /**
     * 取消人工标签
     */
    void removeTag(Long userId, Long tagId);

    /**
     * 获得会员标签（含来源类型）
     */
    List<MemberArchiveRespVO.Tag> getUserTags(Long userId);

    /**
     * 添加跟进记录
     */
    Long addFollow(MemberFollowSaveReqVO reqVO);

    /**
     * 获得跟进记录列表
     */
    List<MemberFollowRecordDO> getFollowList(Long userId);

    /**
     * 获得会员档案
     */
    MemberArchiveRespVO getArchive(Long userId);

    /**
     * 会员筛选
     */
    PageResult<MemberFilterRespVO> filterMembers(MemberFilterReqVO reqVO);

    /**
     * 会员筛选导出数据
     */
    List<MemberExportVO> getExportList(MemberFilterReqVO reqVO);

    /**
     * 客户看板统计（PRD F03）
     */
    java.util.Map<String, Object> getStatistics();

}

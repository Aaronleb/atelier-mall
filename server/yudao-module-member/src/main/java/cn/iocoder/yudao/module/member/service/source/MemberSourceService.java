package cn.iocoder.yudao.module.member.service.source;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.member.controller.admin.source.vo.MemberSourcePageReqVO;
import cn.iocoder.yudao.module.member.controller.admin.source.vo.MemberSourceSaveReqVO;
import cn.iocoder.yudao.module.member.dal.dataobject.source.MemberSourceDO;

import java.util.List;

/**
 * 客户来源 Service 接口（PRD B01）
 */
public interface MemberSourceService {

    // ========== 管理后台 ==========

    PageResult<MemberSourceDO> getSourcePage(MemberSourcePageReqVO reqVO);

    List<MemberSourceDO> getSourceList();

    Long createSource(MemberSourceSaveReqVO reqVO);

    void updateSource(MemberSourceSaveReqVO reqVO);

    void deleteSource(Long id);

    // ========== 用户 App ==========

    /**
     * 获得启用的来源列表（普通入口允许自选）
     */
    List<MemberSourceDO> getEnabledSourceList();

    /**
     * 记录用户首次来源（不覆盖已有来源）
     *
     * @param userId 用户编号
     * @param code   专属码 / 来源编号
     * @return 来源
     */
    MemberSourceDO reportSource(Long userId, String code);

    /**
     * 获得用户已绑定的来源
     */
    MemberSourceDO getUserSource(Long userId);

}

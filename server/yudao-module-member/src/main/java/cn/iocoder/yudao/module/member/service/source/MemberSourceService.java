package cn.iocoder.yudao.module.member.service.source;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.member.controller.admin.source.vo.MemberSourcePageReqVO;
import cn.iocoder.yudao.module.member.controller.admin.source.vo.MemberSourceSaveReqVO;
import cn.iocoder.yudao.module.member.controller.admin.source.vo.MemberSourceVisitLogPageReqVO;
import cn.iocoder.yudao.module.member.controller.app.source.vo.AppMemberSourceVisitReqVO;
import cn.iocoder.yudao.module.member.controller.app.source.vo.AppMemberSourceVisitRespVO;
import cn.iocoder.yudao.module.member.dal.dataobject.source.MemberSourceDO;
import cn.iocoder.yudao.module.member.dal.dataobject.source.MemberSourceVisitLogDO;

import java.util.List;

/**
 * 客户来源 Service 接口（PRD B01 + V2 FR-021）
 */
public interface MemberSourceService {

    // ========== 管理后台 ==========

    PageResult<MemberSourceDO> getSourcePage(MemberSourcePageReqVO reqVO);

    List<MemberSourceDO> getSourceList();

    Long createSource(MemberSourceSaveReqVO reqVO);

    void updateSource(MemberSourceSaveReqVO reqVO);

    void deleteSource(Long id);

    PageResult<MemberSourceVisitLogDO> getVisitLogPage(MemberSourceVisitLogPageReqVO reqVO);

    List<MemberSourceVisitLogDO> getUserVisitLogs(Long userId);

    // ========== 用户 App ==========

    /**
     * 获得启用的来源列表（普通入口允许自选）
     */
    List<MemberSourceDO> getEnabledSourceList();

    /**
     * 记录用户来源（V2：首次来源永不覆盖，最近来源按有效访问更新，并记录访问日志）
     */
    MemberSourceDO reportSource(Long userId, String code);

    /**
     * 上报访客/会员来源访问（允许未登录态，用于注册前上下文留痕与首次/最近归因）
     */
    AppMemberSourceVisitRespVO recordVisit(AppMemberSourceVisitReqVO reqVO, Long userId, String ip, Integer terminal);

    /**
     * 将注册前访客访问记录补关联到新注册/已登录会员（支持按 visitorId 或注册 IP 匹配）
     */
    void bindPreRegisterVisits(Long userId, String visitorId, String registerIp);

    /**
     * 获得用户已绑定的首次来源
     */
    MemberSourceDO getUserSource(Long userId);

}

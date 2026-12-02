package cn.iocoder.yudao.module.member.service.marketing;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.member.controller.admin.marketing.vo.*;
import cn.iocoder.yudao.module.member.dal.dataobject.marketing.MarketingRecordDO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 营销日历 Service 接口（PRD D01–D03）
 */
public interface MarketingCalendarService {

    PageResult<MarketingPlanRespVO> getPlanPage(MarketingPlanPageReqVO reqVO);

    Long createPlan(MarketingPlanSaveReqVO reqVO);

    void updatePlan(MarketingPlanSaveReqVO reqVO);

    void deletePlan(Long id);

    MarketingImportResultVO importPlans(MultipartFile file);

    /**
     * 预览目标人群（返回会员编号列表）
     */
    List<Long> previewAudience(List<Long> targetTagIds, List<Long> excludeTagIds, Integer matchType);

    /**
     * 执行计划：保存人群快照与执行记录
     */
    Long executePlan(Long planId);

    PageResult<MarketingRecordDO> getRecordPage(MarketingRecordPageReqVO reqVO);

    void updateRecord(MarketingRecordUpdateReqVO reqVO);

}

package cn.iocoder.yudao.module.promotion.controller.admin.diy;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.promotion.controller.admin.diy.vo.page.*;
import cn.iocoder.yudao.module.promotion.convert.diy.DiyPageConvert;
import cn.iocoder.yudao.module.promotion.dal.dataobject.diy.DiyPageDO;
import cn.iocoder.yudao.module.promotion.dal.dataobject.diy.DiyPublishLogDO;
import cn.iocoder.yudao.module.promotion.service.diy.DiyPageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 装修页面")
@RestController
@RequestMapping("/promotion/diy-page")
@Validated
public class DiyPageController {

    @Resource
    private DiyPageService diyPageService;

    @PostMapping("/create")
    @Operation(summary = "创建装修页面")
    @PreAuthorize("@ss.hasPermission('promotion:diy-page:create')")
    public CommonResult<Long> createDiyPage(@Valid @RequestBody DiyPageCreateReqVO createReqVO) {
        return success(diyPageService.createDiyPage(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新装修页面")
    @PreAuthorize("@ss.hasPermission('promotion:diy-page:update')")
    public CommonResult<Boolean> updateDiyPage(@Valid @RequestBody DiyPageUpdateReqVO updateReqVO) {
        diyPageService.updateDiyPage(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除装修页面")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('promotion:diy-page:delete')")
    public CommonResult<Boolean> deleteDiyPage(@RequestParam("id") Long id) {
        diyPageService.deleteDiyPage(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得装修页面")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('promotion:diy-page:query')")
    public CommonResult<DiyPageRespVO> getDiyPage(@RequestParam("id") Long id) {
        DiyPageDO diyPage = diyPageService.getDiyPage(id);
        DiyPageRespVO respVO = DiyPageConvert.INSTANCE.convert(diyPage);
        if (diyPage != null && respVO != null) {
            respVO.setHasUnpublishedDraft(hasUnpublishedDraft(diyPage));
        }
        return success(respVO);
    }

    @GetMapping("/list")
    @Operation(summary = "获得装修页面列表")
    @Parameter(name = "ids", description = "编号列表", required = true, example = "1024,2048")
    @PreAuthorize("@ss.hasPermission('promotion:diy-page:query')")
    public CommonResult<List<DiyPageRespVO>> getDiyPageList(@RequestParam("ids") Collection<Long> ids) {
        List<DiyPageDO> list = diyPageService.getDiyPageList(ids);
        return success(DiyPageConvert.INSTANCE.convertList(list));
    }

    @GetMapping("/page")
    @Operation(summary = "获得装修页面分页")
    @PreAuthorize("@ss.hasPermission('promotion:diy-page:query')")
    public CommonResult<PageResult<DiyPageRespVO>> getDiyPagePage(@Valid DiyPagePageReqVO pageVO) {
        PageResult<DiyPageDO> pageResult = diyPageService.getDiyPagePage(pageVO);
        PageResult<DiyPageRespVO> respPage = DiyPageConvert.INSTANCE.convertPage(pageResult);
        if (pageResult.getList() != null && respPage.getList() != null) {
            Map<Long, DiyPageDO> map = pageResult.getList().stream()
                    .collect(Collectors.toMap(DiyPageDO::getId, Function.identity(), (a, b) -> a));
            for (DiyPageRespVO item : respPage.getList()) {
                DiyPageDO origin = map.get(item.getId());
                if (origin != null) {
                    item.setHasUnpublishedDraft(hasUnpublishedDraft(origin));
                }
            }
        }
        return success(respPage);
    }

    @GetMapping("/get-property")
    @Operation(summary = "获得装修页面属性（编辑态优先返回草稿）")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('promotion:diy-page:query')")
    public CommonResult<DiyPagePropertyRespVO> getDiyPageProperty(@RequestParam("id") Long id) {
        DiyPageDO diyPage = diyPageService.getDiyPage(id);
        DiyPagePropertyRespVO vo = DiyPageConvert.INSTANCE.convertPropertyVo(diyPage);
        if (diyPage != null && vo != null && StrUtil.isNotBlank(diyPage.getDraftProperty())) {
            vo.setProperty(diyPage.getDraftProperty());
        }
        return success(vo);
    }

    @PutMapping("/update-property")
    @Operation(summary = "更新装修页面属性（保存草稿，不覆盖线上版本）")
    @PreAuthorize("@ss.hasPermission('promotion:diy-page:update')")
    public CommonResult<Boolean> updateDiyPageProperty(@Valid @RequestBody DiyPagePropertyUpdateRequestVO updateReqVO) {
        diyPageService.updateDiyPageProperty(updateReqVO);
        return success(true);
    }

    @PostMapping("/publish")
    @Operation(summary = "发布装修页面草稿至线上（编辑与发布权限分离 · FR-004）")
    @PreAuthorize("@ss.hasPermission('promotion:diy-page:publish')")
    public CommonResult<DiyPagePublishRespVO> publishDiyPage(@Valid @RequestBody DiyPagePublishReqVO reqVO) {
        return success(diyPageService.publishDiyPage(reqVO));
    }

    @GetMapping("/publish-log/page")
    @Operation(summary = "获得装修页面草稿/发布审计日志分页")
    @PreAuthorize("@ss.hasPermission('promotion:diy-page:query')")
    public CommonResult<PageResult<DiyPublishLogRespVO>> getDiyPublishLogPage(@Valid DiyPublishLogPageReqVO pageReqVO) {
        PageResult<DiyPublishLogDO> pageResult = diyPageService.getDiyPublishLogPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, DiyPublishLogRespVO.class));
    }

    private boolean hasUnpublishedDraft(DiyPageDO page) {
        return StrUtil.isNotBlank(page.getDraftProperty())
                && !StrUtil.equals(page.getDraftProperty(), page.getProperty());
    }

}

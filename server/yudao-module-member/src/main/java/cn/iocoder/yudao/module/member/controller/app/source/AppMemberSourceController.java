package cn.iocoder.yudao.module.member.controller.app.source;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.member.controller.app.source.vo.AppMemberSourceRespVO;
import cn.iocoder.yudao.module.member.controller.app.source.vo.AppMemberSourceVisitReqVO;
import cn.iocoder.yudao.module.member.controller.app.source.vo.AppMemberSourceVisitRespVO;
import cn.iocoder.yudao.module.member.dal.dataobject.source.MemberSourceDO;
import cn.iocoder.yudao.module.member.service.source.MemberSourceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;
import static cn.iocoder.yudao.framework.common.util.servlet.ServletUtils.getClientIP;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;
import static cn.iocoder.yudao.framework.web.core.util.WebFrameworkUtils.getTerminal;

@Tag(name = "用户 App - 客户来源")
@RestController
@RequestMapping("/member/source")
@Validated
public class AppMemberSourceController {

    @Resource
    private MemberSourceService memberSourceService;

    @GetMapping("/list")
    @PermitAll
    @Operation(summary = "获得启用的来源列表（普通入口可自选）")
    public CommonResult<List<AppMemberSourceRespVO>> getSourceList() {
        List<MemberSourceDO> list = memberSourceService.getEnabledSourceList();
        return success(convertList(list, this::convert));
    }

    @GetMapping("/report")
    @Operation(summary = "记录来源（首次不覆盖，最近一次按有效访问更新）")
    @Parameter(name = "code", description = "专属码或来源编号", required = true)
    public CommonResult<AppMemberSourceRespVO> reportSource(@RequestParam("code") String code) {
        return success(convert(memberSourceService.reportSource(getLoginUserId(), code)));
    }

    @PostMapping("/visit")
    @PermitAll
    @Operation(summary = "上报访客/会员来源访问（支持未登录态，识别有效/缺失/无效/停用）")
    public CommonResult<AppMemberSourceVisitRespVO> recordVisit(@RequestBody(required = false) AppMemberSourceVisitReqVO reqVO) {
        return success(memberSourceService.recordVisit(reqVO, getLoginUserId(), getClientIP(), getTerminal()));
    }

    @PostMapping("/bind-visitor")
    @Operation(summary = "登录/注册后手动触发访客访问上下文补关联")
    @Parameter(name = "visitorId", description = "注册前访客标识", required = true)
    public CommonResult<Boolean> bindVisitor(@RequestParam("visitorId") String visitorId) {
        memberSourceService.bindPreRegisterVisits(getLoginUserId(), visitorId, getClientIP());
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得我绑定的首次来源")
    public CommonResult<AppMemberSourceRespVO> getMySource() {
        MemberSourceDO source = memberSourceService.getUserSource(getLoginUserId());
        return success(source != null ? convert(source) : null);
    }

    private AppMemberSourceRespVO convert(MemberSourceDO source) {
        return BeanUtils.toBean(source, AppMemberSourceRespVO.class);
    }

}

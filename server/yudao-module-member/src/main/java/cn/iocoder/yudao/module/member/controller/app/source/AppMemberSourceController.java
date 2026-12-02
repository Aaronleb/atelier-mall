package cn.iocoder.yudao.module.member.controller.app.source;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.member.controller.app.source.vo.AppMemberSourceRespVO;
import cn.iocoder.yudao.module.member.dal.dataobject.source.MemberSourceDO;
import cn.iocoder.yudao.module.member.service.source.MemberSourceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;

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
    @Operation(summary = "记录首次来源（专属码/来源编号）")
    @Parameter(name = "code", description = "专属码或来源编号", required = true)
    public CommonResult<AppMemberSourceRespVO> reportSource(@RequestParam("code") String code) {
        return success(convert(memberSourceService.reportSource(getLoginUserId(), code)));
    }

    @GetMapping("/get")
    @Operation(summary = "获得我绑定的来源")
    public CommonResult<AppMemberSourceRespVO> getMySource() {
        MemberSourceDO source = memberSourceService.getUserSource(getLoginUserId());
        return success(source != null ? convert(source) : null);
    }

    private AppMemberSourceRespVO convert(MemberSourceDO source) {
        return BeanUtils.toBean(source, AppMemberSourceRespVO.class);
    }

}

package cn.iocoder.yudao.module.member.service.productentry;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.member.controller.admin.productentry.vo.*;
import cn.iocoder.yudao.module.member.controller.app.productentry.vo.AppProductEntryResolveRespVO;
import cn.iocoder.yudao.module.member.controller.app.source.vo.AppMemberSourceVisitReqVO;
import cn.iocoder.yudao.module.member.dal.dataobject.productentry.ProductEntryDO;
import cn.iocoder.yudao.module.member.dal.dataobject.productentry.ProductEntryEventDO;
import cn.iocoder.yudao.module.member.dal.dataobject.source.MemberSourceVisitLogDO;
import cn.iocoder.yudao.module.member.dal.mysql.productentry.ProductEntryEventMapper;
import cn.iocoder.yudao.module.member.dal.mysql.productentry.ProductEntryMapper;
import cn.iocoder.yudao.module.member.dal.mysql.source.MemberSourceVisitLogMapper;
import cn.iocoder.yudao.module.member.service.source.MemberSourceService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.member.enums.ErrorCodeConstants.*;

/**
 * 商品专属链接/二维码推广入口 Service 实现（V2 FR-091 ~ FR-092）
 */
@Service
@Validated
@Slf4j
public class ProductEntryServiceImpl implements ProductEntryService {

    private static final String METRIC_DEFINITION =
            "口径说明：访问次数=有效入口打开次数；访问人数=按访客标识/会员去重人数；注册会员数=经该入口访问后完成注册的会员数；" +
            "支付订单数与销售额=有效归因至该入口的已支付订单统计（单位：分，无数据展示0，不做推算）；时区：Asia/Shanghai；" +
            "历史事实按事件发生时的目标商品SPU独立保留，修改入口目标商品不影响历史统计。";

    @Resource
    private ProductEntryMapper productEntryMapper;
    @Resource
    private ProductEntryEventMapper productEntryEventMapper;
    @Resource
    private MemberSourceService memberSourceService;
    @Resource
    private MemberSourceVisitLogMapper memberSourceVisitLogMapper;
    @Resource
    private JdbcTemplate jdbcTemplate;

    @Override
    public PageResult<ProductEntryRespVO> getEntryPage(ProductEntryPageReqVO reqVO) {
        PageResult<ProductEntryDO> page = productEntryMapper.selectPage(reqVO);
        List<ProductEntryRespVO> list = new ArrayList<>();
        for (ProductEntryDO entry : page.getList()) {
            list.add(toRespVO(entry));
        }
        return new PageResult<>(list, page.getTotal());
    }

    @Override
    public ProductEntryRespVO getEntry(Long id) {
        ProductEntryDO entry = productEntryMapper.selectById(id);
        return entry != null ? toRespVO(entry) : null;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createEntry(ProductEntrySaveReqVO reqVO, Long operatorId) {
        String code = StrUtil.isNotBlank(reqVO.getChannelCode())
                ? reqVO.getChannelCode().trim()
                : "pe-" + RandomUtil.randomString(8);
        validateChannelCodeUnique(null, code);

        SpuSnapshot spu = querySpuSnapshot(reqVO.getSpuId());
        ProductEntryDO entry = ProductEntryDO.builder()
                .name(reqVO.getName().trim())
                .channelCode(code)
                .spuId(reqVO.getSpuId())
                .spuName(spu.name)
                .status(reqVO.getStatus() != null ? reqVO.getStatus() : 0)
                .startTime(reqVO.getStartTime())
                .endTime(reqVO.getEndTime())
                .remark(reqVO.getRemark())
                .changeHistoryJson("[]")
                .build();
        productEntryMapper.insert(entry);
        return entry.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateEntry(ProductEntrySaveReqVO reqVO, Long operatorId) {
        if (reqVO.getId() == null) {
            throw exception(PRODUCT_ENTRY_NOT_EXISTS);
        }
        ProductEntryDO existing = productEntryMapper.selectById(reqVO.getId());
        if (existing == null) {
            throw exception(PRODUCT_ENTRY_NOT_EXISTS);
        }
        String code = StrUtil.isNotBlank(reqVO.getChannelCode())
                ? reqVO.getChannelCode().trim()
                : existing.getChannelCode();
        validateChannelCodeUnique(reqVO.getId(), code);

        Long newSpuId = reqVO.getSpuId() != null ? reqVO.getSpuId() : existing.getSpuId();
        SpuSnapshot spu = querySpuSnapshot(newSpuId);

        String historyJson = existing.getChangeHistoryJson();
        if (!Objects.equals(existing.getSpuId(), newSpuId)) {
            // FR-091: 记录目标商品变更历史，且绝不修改历史 mall_product_entry_event 中的原 spu_id
            historyJson = appendChangeHistory(historyJson, existing.getSpuId(), newSpuId,
                    operatorId, StrUtil.blankToDefault(reqVO.getRemark(), "调整目标商品"));
        }

        productEntryMapper.updateById(ProductEntryDO.builder()
                .id(reqVO.getId())
                .name(StrUtil.blankToDefault(reqVO.getName(), existing.getName()))
                .channelCode(code)
                .spuId(newSpuId)
                .spuName(spu.name)
                .status(reqVO.getStatus() != null ? reqVO.getStatus() : existing.getStatus())
                .startTime(reqVO.getStartTime())
                .endTime(reqVO.getEndTime())
                .remark(reqVO.getRemark())
                .changeHistoryJson(historyJson)
                .build());
    }

    @Override
    public void updateEntryStatus(Long id, Integer status) {
        if (productEntryMapper.selectById(id) == null) {
            throw exception(PRODUCT_ENTRY_NOT_EXISTS);
        }
        productEntryMapper.updateById(ProductEntryDO.builder().id(id).status(status).build());
    }

    @Override
    public void deleteEntry(Long id) {
        if (productEntryMapper.selectById(id) == null) {
            throw exception(PRODUCT_ENTRY_NOT_EXISTS);
        }
        productEntryMapper.deleteById(id);
    }

    @Override
    public ProductEntryStatsRespVO getStats(ProductEntryStatsReqVO reqVO) {
        Long entryId = reqVO != null ? reqVO.getEntryId() : null;
        String channelCode = reqVO != null ? StrUtil.trimToNull(reqVO.getChannelCode()) : null;
        Long spuId = reqVO != null ? reqVO.getSpuId() : null;
        LocalDateTime startTime = reqVO != null ? reqVO.getStartTime() : null;
        LocalDateTime endTime = reqVO != null ? reqVO.getEndTime() : null;

        List<ProductEntryDO> entries = productEntryMapper.selectList();
        if (entryId != null) {
            entries = entries.stream().filter(e -> Objects.equals(e.getId(), entryId)).toList();
        }
        if (channelCode != null) {
            entries = entries.stream().filter(e -> Objects.equals(e.getChannelCode(), channelCode)).toList();
        }

        List<ProductEntryEventDO> events = productEntryEventMapper.selectListForStats(
                entryId, channelCode, spuId, startTime, endTime);

        Map<Long, List<ProductEntryEventDO>> eventsByEntry = new HashMap<>();
        Map<String, List<ProductEntryEventDO>> eventsByEntryAndSpu = new LinkedHashMap<>();

        for (ProductEntryEventDO ev : events) {
            if (!Objects.equals("VALID", ev.getRecognizeStatus())) {
                continue;
            }
            eventsByEntry.computeIfAbsent(ev.getEntryId(), k -> new ArrayList<>()).add(ev);
            String key = ev.getEntryId() + ":" + ev.getSpuId();
            eventsByEntryAndSpu.computeIfAbsent(key, k -> new ArrayList<>()).add(ev);
        }

        List<ProductEntryStatsRespVO.EntrySummary> summaries = new ArrayList<>();
        for (ProductEntryDO entry : entries) {
            List<ProductEntryEventDO> list = eventsByEntry.getOrDefault(entry.getId(), Collections.emptyList());
            Metrics m = aggregateMetrics(list);
            ProductEntryStatsRespVO.EntrySummary s = new ProductEntryStatsRespVO.EntrySummary();
            s.setEntryId(entry.getId());
            s.setEntryName(entry.getName());
            s.setChannelCode(entry.getChannelCode());
            s.setCurrentSpuId(entry.getSpuId());
            s.setCurrentSpuName(entry.getSpuName());
            s.setVisitCount(m.visitCount);
            s.setVisitorCount(m.visitorCount);
            s.setRegisterCount(m.registerCount);
            s.setPaidOrderCount(m.paidOrderCount);
            s.setPaidAmount(m.paidAmount);
            summaries.add(s);
        }

        List<ProductEntryStatsRespVO.SpuFactBreakdown> breakdowns = new ArrayList<>();
        for (List<ProductEntryEventDO> group : eventsByEntryAndSpu.values()) {
            if (group.isEmpty()) {
                continue;
            }
            ProductEntryEventDO sample = group.get(0);
            Metrics m = aggregateMetrics(group);
            ProductEntryStatsRespVO.SpuFactBreakdown b = new ProductEntryStatsRespVO.SpuFactBreakdown();
            b.setEntryId(sample.getEntryId());
            b.setChannelCode(sample.getChannelCode());
            b.setSpuId(sample.getSpuId());
            b.setVisitCount(m.visitCount);
            b.setVisitorCount(m.visitorCount);
            b.setRegisterCount(m.registerCount);
            b.setPaidOrderCount(m.paidOrderCount);
            b.setPaidAmount(m.paidAmount);
            breakdowns.add(b);
        }

        ProductEntryStatsRespVO resp = new ProductEntryStatsRespVO();
        resp.setMetricDefinition(METRIC_DEFINITION);
        resp.setTimezone("Asia/Shanghai");
        resp.setLastUpdatedTime(LocalDateTime.now());
        resp.setList(summaries);
        resp.setSpuBreakdown(breakdowns);
        return resp;
    }

    @Override
    public void recordAttributionEvent(Long entryId, String channelCode, Long spuId, String eventType,
                                       String visitorId, Long userId, Long orderId, Integer payPrice) {
        ProductEntryDO entry = entryId != null ? productEntryMapper.selectById(entryId)
                : (StrUtil.isNotBlank(channelCode) ? productEntryMapper.selectByChannelCode(channelCode.trim()) : null);
        if (entry == null) {
            throw exception(PRODUCT_ENTRY_NOT_EXISTS);
        }
        productEntryEventMapper.insert(ProductEntryEventDO.builder()
                .entryId(entry.getId())
                .channelCode(entry.getChannelCode())
                .spuId(spuId != null ? spuId : entry.getSpuId())
                .eventType(StrUtil.blankToDefault(eventType, "VISIT").toUpperCase())
                .visitorId(visitorId)
                .userId(userId)
                .orderId(orderId)
                .payPrice(payPrice != null ? payPrice : 0)
                .recognizeStatus("VALID")
                .eventTime(LocalDateTime.now())
                .build());
    }

    @Override
    public void recordRegisterByVisitorIfPresent(String visitorId, Long userId) {
        if (StrUtil.isBlank(visitorId) || userId == null) {
            return;
        }
        try {
            ProductEntryEventDO visit = productEntryEventMapper.selectLatestVisitByVisitorId(visitorId.trim());
            if (visit == null) {
                return;
            }
            productEntryEventMapper.insert(ProductEntryEventDO.builder()
                    .entryId(visit.getEntryId())
                    .channelCode(visit.getChannelCode())
                    .spuId(visit.getSpuId())
                    .eventType("REGISTER")
                    .visitorId(visitorId.trim())
                    .userId(userId)
                    .payPrice(0)
                    .recognizeStatus("VALID")
                    .eventTime(LocalDateTime.now())
                    .build());
        } catch (Exception ex) {
            log.warn("[recordRegisterByVisitorIfPresent] 记录商品专属入口注册归因异常 visitorId={}", visitorId, ex);
        }
    }

    @Override
    public void recordOrderPaidByUser(Long userId, Long orderId, Integer payPrice, Collection<Long> spuIds) {
        if (userId == null || orderId == null || CollUtil.isEmpty(spuIds)) {
            return;
        }
        try {
            for (Long spuId : new LinkedHashSet<>(spuIds)) {
                if (spuId == null) {
                    continue;
                }
                MemberSourceVisitLogDO visit = memberSourceVisitLogMapper
                        .selectLatestProductEntryByUserIdAndSpuId(userId, spuId);
                if (visit == null || StrUtil.isBlank(visit.getSourceCode())) {
                    continue;
                }
                ProductEntryDO entry = productEntryMapper.selectByChannelCode(visit.getSourceCode());
                if (entry == null || productEntryEventMapper.existsOrderPaid(entry.getId(), orderId)) {
                    continue;
                }
                recordAttributionEvent(entry.getId(), entry.getChannelCode(), spuId, "ORDER_PAID",
                        visit.getVisitorId(), userId, orderId, payPrice);
            }
        } catch (Exception ex) {
            log.warn("[recordOrderPaidByUser] 订单支付入口归因异常 userId={} orderId={}", userId, orderId, ex);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AppProductEntryResolveRespVO resolveEntry(String code, String visitorId, Long userId,
                                                     String ip, Integer terminal) {
        AppProductEntryResolveRespVO resp = new AppProductEntryResolveRespVO();
        resp.setChannelCode(code);
        resp.setFallbackPath("/pages/index/index");

        if (StrUtil.isBlank(code)) {
            resp.setValid(false);
            resp.setReasonCode("NOT_FOUND");
            resp.setMessage("推广入口参数缺失或已失效");
            return resp;
        }

        ProductEntryDO entry = productEntryMapper.selectByChannelCode(code.trim());
        if (entry == null) {
            resp.setValid(false);
            resp.setReasonCode("NOT_FOUND");
            resp.setMessage("该推广入口不存在或已失效");
            return resp;
        }

        resp.setEntryId(entry.getId());
        resp.setEntryName(entry.getName());
        resp.setChannelCode(entry.getChannelCode());
        resp.setSpuId(entry.getSpuId());

        LocalDateTime now = LocalDateTime.now();
        if (!Objects.equals(0, entry.getStatus())) {
            recordResolveEvent(entry, visitorId, userId, "DISABLED", now);
            resp.setValid(false);
            resp.setReasonCode("DISABLED");
            resp.setMessage("该推广入口已停用，请返回首页继续浏览");
            return resp;
        }
        if ((entry.getStartTime() != null && now.isBefore(entry.getStartTime()))
                || (entry.getEndTime() != null && now.isAfter(entry.getEndTime()))) {
            recordResolveEvent(entry, visitorId, userId, "EXPIRED", now);
            resp.setValid(false);
            resp.setReasonCode("EXPIRED");
            resp.setMessage("该推广入口不在有效期内，请返回首页继续浏览");
            return resp;
        }

        SpuSnapshot spu = querySpuSnapshot(entry.getSpuId());
        resp.setSpuName(StrUtil.blankToDefault(spu.name, entry.getSpuName()));
        if (!spu.onShelf) {
            recordResolveEvent(entry, visitorId, userId, "SPU_OFF_SHELF", now);
            resp.setValid(false);
            resp.setReasonCode("SPU_OFF_SHELF");
            resp.setMessage("目标商品已下架或暂不可售，请浏览其他商品");
            return resp;
        }

        // 有效入口：记录入口访问事实 + 同步写入来源访问日志
        recordResolveEvent(entry, visitorId, userId, "VALID", now);
        try {
            AppMemberSourceVisitReqVO visitReq = new AppMemberSourceVisitReqVO();
            visitReq.setVisitorId(visitorId);
            visitReq.setSourceCode(entry.getChannelCode());
            visitReq.setEntryType("PRODUCT_ENTRY");
            visitReq.setSpuId(entry.getSpuId());
            memberSourceService.recordVisit(visitReq, userId, ip, terminal);
        } catch (Exception ex) {
            log.warn("[resolveEntry] 同步写入来源访问日志失败 code={}", code, ex);
        }

        resp.setValid(true);
        resp.setReasonCode("VALID");
        resp.setMessage("解析成功");
        resp.setTargetPath("/pages/goods/index?id=" + entry.getSpuId());
        return resp;
    }

    private void recordResolveEvent(ProductEntryDO entry, String visitorId, Long userId,
                                    String recognizeStatus, LocalDateTime now) {
        productEntryEventMapper.insert(ProductEntryEventDO.builder()
                .entryId(entry.getId())
                .channelCode(entry.getChannelCode())
                .spuId(entry.getSpuId())
                .eventType("VISIT")
                .visitorId(visitorId)
                .userId(userId)
                .payPrice(0)
                .recognizeStatus(recognizeStatus)
                .eventTime(now)
                .build());
    }

    private ProductEntryRespVO toRespVO(ProductEntryDO entry) {
        ProductEntryRespVO vo = BeanUtils.toBean(entry, ProductEntryRespVO.class);
        SpuSnapshot spu = querySpuSnapshot(entry.getSpuId());
        if (StrUtil.isNotBlank(spu.name)) {
            vo.setSpuName(spu.name);
        }
        vo.setSpuOffShelfRisk(!spu.onShelf);
        vo.setSpuStatusText(spu.statusText);
        vo.setEntryPath("/pages/public/entry?code=" + entry.getChannelCode());
        return vo;
    }

    private Metrics aggregateMetrics(List<ProductEntryEventDO> events) {
        long visitCount = 0;
        Set<String> uniqueVisitors = new HashSet<>();
        Set<Long> registerUsers = new HashSet<>();
        Set<Long> paidOrders = new HashSet<>();
        long paidOrderCount = 0;
        long paidAmount = 0;

        for (ProductEntryEventDO ev : events) {
            if ("VISIT".equalsIgnoreCase(ev.getEventType())) {
                visitCount++;
                if (ev.getUserId() != null) {
                    uniqueVisitors.add("U:" + ev.getUserId());
                } else if (StrUtil.isNotBlank(ev.getVisitorId())) {
                    uniqueVisitors.add("V:" + ev.getVisitorId());
                } else {
                    uniqueVisitors.add("E:" + ev.getId());
                }
            } else if ("REGISTER".equalsIgnoreCase(ev.getEventType())) {
                if (ev.getUserId() != null) {
                    registerUsers.add(ev.getUserId());
                }
            } else if ("ORDER_PAID".equalsIgnoreCase(ev.getEventType())) {
                if (ev.getOrderId() == null || paidOrders.add(ev.getOrderId())) {
                    paidOrderCount++;
                    paidAmount += (ev.getPayPrice() != null ? ev.getPayPrice() : 0);
                }
            }
        }
        return new Metrics(visitCount, uniqueVisitors.size(), registerUsers.size(), paidOrderCount, paidAmount);
    }

    private void validateChannelCodeUnique(Long id, String code) {
        ProductEntryDO exists = productEntryMapper.selectByChannelCode(code);
        if (exists != null && !Objects.equals(exists.getId(), id)) {
            throw exception(PRODUCT_ENTRY_CODE_DUPLICATE);
        }
    }

    @SuppressWarnings("unchecked")
    private String appendChangeHistory(String existingJson, Long oldSpuId, Long newSpuId,
                                       Long operatorId, String reason) {
        List<Map<String, Object>> history = new ArrayList<>();
        if (StrUtil.isNotBlank(existingJson)) {
            try {
                List<?> parsed = JsonUtils.parseObject(existingJson, List.class);
                if (CollUtil.isNotEmpty(parsed)) {
                    for (Object item : parsed) {
                        if (item instanceof Map<?, ?> m) {
                            history.add((Map<String, Object>) m);
                        }
                    }
                }
            } catch (Exception ignored) {
                // ignore malformed legacy json
            }
        }
        Map<String, Object> entry = new LinkedHashMap<>();
        entry.put("oldSpuId", oldSpuId);
        entry.put("newSpuId", newSpuId);
        entry.put("operatorId", operatorId);
        entry.put("reason", reason);
        entry.put("changeTime", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        history.add(entry);
        return JsonUtils.toJsonString(history);
    }

    private SpuSnapshot querySpuSnapshot(Long spuId) {
        if (spuId == null) {
            return new SpuSnapshot(null, false, "未配置商品");
        }
        try {
            List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                    "SELECT id, name, status, deleted FROM product_spu WHERE id = ? LIMIT 1", spuId);
            if (rows.isEmpty()) {
                return new SpuSnapshot("商品#" + spuId, false, "商品不存在");
            }
            Map<String, Object> row = rows.get(0);
            String name = Objects.toString(row.get("name"), "商品#" + spuId);
            Object deletedObj = row.get("deleted");
            boolean deleted = Boolean.TRUE.equals(deletedObj)
                    || (deletedObj instanceof Number n && n.intValue() != 0);
            int status = row.get("status") instanceof Number n ? n.intValue() : 0;
            if (deleted) {
                return new SpuSnapshot(name, false, "已删除");
            }
            // ProductSpuStatusEnum.ENABLE = 1
            if (status == 1) {
                return new SpuSnapshot(name, true, "在架可售");
            }
            return new SpuSnapshot(name, false, "已下架");
        } catch (Exception ex) {
            log.warn("[querySpuSnapshot] 查询商品状态失败 spuId={}", spuId, ex);
            return new SpuSnapshot("商品#" + spuId, false, "状态未知");
        }
    }

    private record SpuSnapshot(String name, boolean onShelf, String statusText) {
    }

    private record Metrics(long visitCount, long visitorCount, long registerCount,
                           long paidOrderCount, long paidAmount) {
    }

}

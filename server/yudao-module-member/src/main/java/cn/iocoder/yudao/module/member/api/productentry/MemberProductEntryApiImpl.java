package cn.iocoder.yudao.module.member.api.productentry;

import cn.iocoder.yudao.module.member.service.productentry.ProductEntryService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.Collection;

@Service
public class MemberProductEntryApiImpl implements MemberProductEntryApi {

    @Resource
    private ProductEntryService productEntryService;

    @Override
    public void recordOrderPaid(Long userId, Long orderId, Integer payPrice, Collection<Long> spuIds) {
        productEntryService.recordOrderPaidByUser(userId, orderId, payPrice, spuIds);
    }

}

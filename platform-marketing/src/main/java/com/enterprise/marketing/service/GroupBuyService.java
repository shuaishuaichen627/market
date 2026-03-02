package com.enterprise.marketing.service;

import com.enterprise.marketing.dto.GroupBuyJoinDTO;
import com.enterprise.marketing.dto.GroupBuyStartDTO;
import com.enterprise.marketing.vo.GroupBuyDetailVO;
import com.enterprise.marketing.vo.GroupBuyRecordVO;

/**
 * 拼团服务接口
 */
public interface GroupBuyService {
    
    /**
     * 发起拼团
     */
    GroupBuyRecordVO startGroupBuy(GroupBuyStartDTO dto);
    
    /**
     * 参与拼团
     */
    GroupBuyRecordVO joinGroupBuy(GroupBuyJoinDTO dto);
    
    /**
     * 查询拼团详情
     */
    GroupBuyDetailVO getGroupBuyDetail(String groupNo);
    
    /**
     * 拼团成功回调
     */
    void groupBuySuccess(String groupNo);
    
    /**
     * 拼团超时处理
     */
    void groupBuyTimeout(String groupNo);
}


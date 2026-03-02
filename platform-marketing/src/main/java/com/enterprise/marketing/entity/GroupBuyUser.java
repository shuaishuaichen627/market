package com.enterprise.marketing.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.enterprise.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 拼团用户实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("group_buy_user")
public class GroupBuyUser extends BaseEntity {
    
    private Long activityId;
    
    private String groupNo;
    
    private Long userId;
    
    private Long orderId;
    
    private Integer isLeader;
    
    private Integer status;
}


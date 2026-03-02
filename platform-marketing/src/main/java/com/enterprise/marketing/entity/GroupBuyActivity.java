package com.enterprise.marketing.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.enterprise.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 拼团活动实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("group_buy_activity")
public class GroupBuyActivity extends BaseEntity {
    
    private Long productId;
    
    private String activityName;
    
    private String activityDesc;
    
    private BigDecimal originalPrice;
    
    private BigDecimal groupPrice;
    
    private Integer groupSize;
    
    private Integer stock;
    
    private Integer soldCount;
    
    private LocalDateTime startTime;
    
    private LocalDateTime endTime;
    
    private Integer limitPerUser;
    
    private Integer status;
    
    private Integer timeoutHours;
}


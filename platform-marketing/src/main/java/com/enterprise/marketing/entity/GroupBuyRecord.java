package com.enterprise.marketing.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.enterprise.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 拼团记录实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("group_buy_record")
public class GroupBuyRecord extends BaseEntity {
    
    private Long activityId;
    
    private String groupNo;
    
    private Long leaderId;
    
    private Integer groupSize;
    
    private Integer currentCount;
    
    private Integer status;
    
    private LocalDateTime startTime;
    
    private LocalDateTime expireTime;
    
    private LocalDateTime completeTime;
}


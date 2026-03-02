package com.enterprise.marketing.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class GroupBuyRecordVO {
    private Long id;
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


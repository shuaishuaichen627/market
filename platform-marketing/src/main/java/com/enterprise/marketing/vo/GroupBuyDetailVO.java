package com.enterprise.marketing.vo;

import com.enterprise.marketing.entity.GroupBuyUser;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class GroupBuyDetailVO {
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
    private List<GroupBuyUser> users;
}


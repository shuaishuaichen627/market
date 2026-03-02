package com.enterprise.marketing.dto;

import lombok.Data;
import javax.validation.constraints.NotNull;

@Data
public class GroupBuyStartDTO {
    
    @NotNull(message = "活动ID不能为空")
    private Long activityId;
    
    @NotNull(message = "用户ID不能为空")
    private Long userId;
}


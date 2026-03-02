package com.enterprise.marketing.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class GroupBuyJoinDTO {
    
    @NotBlank(message = "拼团编号不能为空")
    private String groupNo;
    
    @NotNull(message = "用户ID不能为空")
    private Long userId;
}


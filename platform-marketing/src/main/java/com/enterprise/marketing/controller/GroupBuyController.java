package com.enterprise.marketing.controller;

import com.enterprise.common.result.Result;
import com.enterprise.marketing.dto.GroupBuyJoinDTO;
import com.enterprise.marketing.dto.GroupBuyStartDTO;
import com.enterprise.marketing.service.GroupBuyService;
import com.enterprise.marketing.vo.GroupBuyDetailVO;
import com.enterprise.marketing.vo.GroupBuyRecordVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * 拼团控制器
 */
@Slf4j
@RestController
@RequestMapping("/groupbuy")
@Tag(name = "拼团管理")
public class GroupBuyController {

    @Resource
    private GroupBuyService groupBuyService;

    @PostMapping("/start")
    @Operation(summary = "发起拼团")
    public Result<GroupBuyRecordVO> startGroupBuy(@Validated @RequestBody GroupBuyStartDTO dto) {
        GroupBuyRecordVO vo = groupBuyService.startGroupBuy(dto);
        return Result.success(vo);
    }

    @PostMapping("/join")
    @Operation(summary = "参与拼团")
    public Result<GroupBuyRecordVO> joinGroupBuy(@Validated @RequestBody GroupBuyJoinDTO dto) {
        GroupBuyRecordVO vo = groupBuyService.joinGroupBuy(dto);
        return Result.success(vo);
    }

    @GetMapping("/detail/{groupNo}")
    @Operation(summary = "查询拼团详情")
    public Result<GroupBuyDetailVO> getGroupBuyDetail(@PathVariable String groupNo) {
        GroupBuyDetailVO vo = groupBuyService.getGroupBuyDetail(groupNo);
        return Result.success(vo);
    }
}


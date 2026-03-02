package com.enterprise.marketing.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.enterprise.common.constant.RedisKeyConstants;
import com.enterprise.common.exception.BusinessException;
import com.enterprise.common.result.ResultCode;
import com.enterprise.common.util.DistributedLockUtil;
import com.enterprise.marketing.dto.GroupBuyJoinDTO;
import com.enterprise.marketing.dto.GroupBuyStartDTO;
import com.enterprise.marketing.entity.GroupBuyActivity;
import com.enterprise.marketing.entity.GroupBuyRecord;
import com.enterprise.marketing.entity.GroupBuyUser;
import com.enterprise.marketing.mapper.GroupBuyActivityMapper;
import com.enterprise.marketing.mapper.GroupBuyRecordMapper;
import com.enterprise.marketing.mapper.GroupBuyUserMapper;
import com.enterprise.marketing.mq.GroupBuyMessageProducer;
import com.enterprise.marketing.service.GroupBuyService;
import com.enterprise.marketing.vo.GroupBuyDetailVO;
import com.enterprise.marketing.vo.GroupBuyRecordVO;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RedissonClient;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 拼团服务实现
 */
@Slf4j
@Service
public class GroupBuyServiceImpl implements GroupBuyService {

    @Resource
    private GroupBuyActivityMapper activityMapper;

    @Resource
    private GroupBuyRecordMapper recordMapper;

    @Resource
    private GroupBuyUserMapper userMapper;

    @Resource
    private DistributedLockUtil lockUtil;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Resource
    private RedissonClient redissonClient;

    @Resource
    private GroupBuyMessageProducer messageProducer;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public GroupBuyRecordVO startGroupBuy(GroupBuyStartDTO dto) {
        Long activityId = dto.getActivityId();
        Long userId = dto.getUserId();

        // 查询活动信息
        GroupBuyActivity activity = activityMapper.selectById(activityId);
        if (activity == null) {
            throw new BusinessException(ResultCode.MARKETING_ACTIVITY_NOT_EXIST);
        }

        // 校验活动状态
        validateActivity(activity);

        // 分布式锁防止重复开团
        String lockKey = RedisKeyConstants.DISTRIBUTED_LOCK_PREFIX + "groupbuy:start:" + userId;
        return lockUtil.executeWithLock(lockKey, () -> {
            // 检查用户是否已参与该活动
            checkUserParticipation(activityId, userId, activity.getLimitPerUser());

            // 生成拼团编号
            String groupNo = generateGroupNo();

            // 创建拼团记录
            GroupBuyRecord record = new GroupBuyRecord();
            record.setActivityId(activityId);
            record.setGroupNo(groupNo);
            record.setLeaderId(userId);
            record.setGroupSize(activity.getGroupSize());
            record.setCurrentCount(1);
            record.setStatus(1); // 进行中
            record.setStartTime(LocalDateTime.now());
            record.setExpireTime(LocalDateTime.now().plusHours(activity.getTimeoutHours()));
            recordMapper.insert(record);

            // 创建团长记录
            GroupBuyUser groupUser = new GroupBuyUser();
            groupUser.setActivityId(activityId);
            groupUser.setGroupNo(groupNo);
            groupUser.setUserId(userId);
            groupUser.setIsLeader(1);
            groupUser.setStatus(1);
            userMapper.insert(groupUser);

            // 缓存拼团信息到 Redis
            cacheGroupBuyInfo(groupNo, record);

            // 发送延迟消息，处理拼团超时
            messageProducer.sendGroupBuyTimeoutMessage(groupNo, activity.getTimeoutHours());

            // 返回结果
            GroupBuyRecordVO vo = new GroupBuyRecordVO();
            BeanUtils.copyProperties(record, vo);
            return vo;
        });
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public GroupBuyRecordVO joinGroupBuy(GroupBuyJoinDTO dto) {
        String groupNo = dto.getGroupNo();
        Long userId = dto.getUserId();

        // 分布式锁防止超卖
        String lockKey = RedisKeyConstants.DISTRIBUTED_LOCK_PREFIX + "groupbuy:join:" + groupNo;
        return lockUtil.executeWithLock(lockKey, () -> {
            // 查询拼团记录
            GroupBuyRecord record = recordMapper.selectOne(
                new LambdaQueryWrapper<GroupBuyRecord>()
                    .eq(GroupBuyRecord::getGroupNo, groupNo)
            );

            if (record == null) {
                throw new BusinessException(ResultCode.MARKETING_ACTIVITY_NOT_EXIST);
            }

            // 校验拼团状态
            if (record.getStatus() != 1) {
                throw new BusinessException("拼团已结束");
            }

            if (record.getExpireTime().isBefore(LocalDateTime.now())) {
                throw new BusinessException(ResultCode.GROUP_BUY_TIMEOUT);
            }

            if (record.getCurrentCount() >= record.getGroupSize()) {
                throw new BusinessException(ResultCode.GROUP_BUY_FULL);
            }

            // 查询活动信息
            GroupBuyActivity activity = activityMapper.selectById(record.getActivityId());
            checkUserParticipation(activity.getId(), userId, activity.getLimitPerUser());

            // 创建参团记录
            GroupBuyUser groupUser = new GroupBuyUser();
            groupUser.setActivityId(record.getActivityId());
            groupUser.setGroupNo(groupNo);
            groupUser.setUserId(userId);
            groupUser.setIsLeader(0);
            groupUser.setStatus(1);
            userMapper.insert(groupUser);

            // 更新拼团人数
            record.setCurrentCount(record.getCurrentCount() + 1);
            recordMapper.updateById(record);

            // 更新 Redis 缓存
            updateGroupBuyCache(groupNo, record);

            // 判断是否拼团成功
            if (record.getCurrentCount().equals(record.getGroupSize())) {
                groupBuySuccess(groupNo);
            }

            GroupBuyRecordVO vo = new GroupBuyRecordVO();
            BeanUtils.copyProperties(record, vo);
            return vo;
        });
    }

    @Override
    public GroupBuyDetailVO getGroupBuyDetail(String groupNo) {
        // 先从缓存获取
        String cacheKey = RedisKeyConstants.GROUP_BUY_PREFIX + groupNo;
        // 实现缓存逻辑...
        
        GroupBuyRecord record = recordMapper.selectOne(
            new LambdaQueryWrapper<GroupBuyRecord>()
                .eq(GroupBuyRecord::getGroupNo, groupNo)
        );

        if (record == null) {
            throw new BusinessException(ResultCode.MARKETING_ACTIVITY_NOT_EXIST);
        }

        List<GroupBuyUser> users = userMapper.selectList(
            new LambdaQueryWrapper<GroupBuyUser>()
                .eq(GroupBuyUser::getGroupNo, groupNo)
        );

        GroupBuyDetailVO vo = new GroupBuyDetailVO();
        BeanUtils.copyProperties(record, vo);
        vo.setUsers(users);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void groupBuySuccess(String groupNo) {
        log.info("拼团成功: {}", groupNo);
        
        GroupBuyRecord record = recordMapper.selectOne(
            new LambdaQueryWrapper<GroupBuyRecord>()
                .eq(GroupBuyRecord::getGroupNo, groupNo)
        );

        record.setStatus(2); // 成功
        record.setCompleteTime(LocalDateTime.now());
        recordMapper.updateById(record);

        // 发送拼团成功消息，通知订单服务
        messageProducer.sendGroupBuySuccessMessage(groupNo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void groupBuyTimeout(String groupNo) {
        log.info("拼团超时: {}", groupNo);
        
        GroupBuyRecord record = recordMapper.selectOne(
            new LambdaQueryWrapper<GroupBuyRecord>()
                .eq(GroupBuyRecord::getGroupNo, groupNo)
        );

        if (record != null && record.getStatus() == 1) {
            record.setStatus(3); // 失败
            recordMapper.updateById(record);

            // 发送拼团失败消息，通知订单服务退款
            messageProducer.sendGroupBuyFailMessage(groupNo);
        }
    }

    private void validateActivity(GroupBuyActivity activity) {
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(activity.getStartTime())) {
            throw new BusinessException(ResultCode.MARKETING_ACTIVITY_NOT_START);
        }
        if (now.isAfter(activity.getEndTime())) {
            throw new BusinessException(ResultCode.MARKETING_ACTIVITY_END);
        }
        if (activity.getStatus() != 1) {
            throw new BusinessException("活动已下架");
        }
        if (activity.getStock() <= 0) {
            throw new BusinessException(ResultCode.PRODUCT_STOCK_NOT_ENOUGH);
        }
    }

    private void checkUserParticipation(Long activityId, Long userId, Integer limitPerUser) {
        int count = userMapper.selectCount(
            new LambdaQueryWrapper<GroupBuyUser>()
                .eq(GroupBuyUser::getActivityId, activityId)
                .eq(GroupBuyUser::getUserId, userId)
        );

        if (count >= limitPerUser) {
            throw new BusinessException("超过参与次数限制");
        }
    }

    private String generateGroupNo() {
        return "GB" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 8);
    }

    private void cacheGroupBuyInfo(String groupNo, GroupBuyRecord record) {
        String key = RedisKeyConstants.GROUP_BUY_PREFIX + groupNo;
        // 实现缓存逻辑
        stringRedisTemplate.opsForValue().set(key, String.valueOf(record.getCurrentCount()), 
            24, TimeUnit.HOURS);
    }

    private void updateGroupBuyCache(String groupNo, GroupBuyRecord record) {
        String key = RedisKeyConstants.GROUP_BUY_PREFIX + groupNo;
        stringRedisTemplate.opsForValue().set(key, String.valueOf(record.getCurrentCount()), 
            24, TimeUnit.HOURS);
    }
}


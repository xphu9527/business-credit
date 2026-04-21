package com.lesheng.auth.scheduler;

import com.lesheng.mapper.TokenBlacklistMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 令牌黑名单定时清理任务
 * <p>
 * 每天凌晨3点清理已过期的黑名单记录
 *
 * @author xphu
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class BlacklistCleanupScheduler {

    private final TokenBlacklistMapper tokenBlacklistMapper;

    @Scheduled(cron = "0 0 3 * * ?")
    public void cleanExpiredTokens() {
        int deleted = tokenBlacklistMapper.deleteExpired();
        if (deleted > 0) {
            log.info("清理过期黑名单记录 {} 条", deleted);
        }
    }
}

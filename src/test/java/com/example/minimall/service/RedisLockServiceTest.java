package com.example.minimall.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RedisLockServiceTest {

    @Mock
    private StringRedisTemplate stringRedisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    @InjectMocks
    private RedisLockService redisLockService;

    @Test
    void tryLockReturnsTrueWhenRedisSetNxSuccess() {
        when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.setIfAbsent("lock:key", "abc", Duration.ofSeconds(5))).thenReturn(true);

        boolean locked = redisLockService.tryLock("lock:key", "abc", Duration.ofSeconds(5));

        assertThat(locked).isTrue();
    }

    @Test
    void unlockDeletesKeyOnlyWhenValueMatches() {
        when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("lock:key")).thenReturn("abc");

        redisLockService.unlock("lock:key", "abc");

        verify(stringRedisTemplate).delete("lock:key");
    }

    @Test
    void unlockDoesNotDeleteOtherOwnersLock() {
        when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("lock:key")).thenReturn("other");

        redisLockService.unlock("lock:key", "abc");

        verify(stringRedisTemplate, never()).delete("lock:key");
    }
}

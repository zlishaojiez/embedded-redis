package io.github.zlishaojiez.embed.redis.spring.boot3.autoconfigure;

import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.redisson.spring.starter.RedissonAutoConfigurationV2;
import org.springframework.boot.test.util.TestPropertyValues;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import redis.embedded.RedisInstance;
import redis.embedded.RedisServer;

import static org.assertj.core.api.Assertions.assertThat;

class EmbeddedRedisAutoConfigurationTest {

    private AnnotationConfigApplicationContext context;

    @BeforeEach
    void init() {
        this.context = new AnnotationConfigApplicationContext();
    }

    @AfterEach
    void tearDown() {
        if (this.context != null) {
            this.context.close();
        }
    }

    @Test
    void redisServerIsActive() {
        final int redisPort = 6379;

        TestPropertyValues.of("spring.data.redis.port=" + redisPort).applyTo(this.context);
        this.context.register(RedissonAutoConfigurationV2.class,
                EmbeddedRedisAutoConfiguration.class);
        this.context.refresh();

        final Map<String, RedisServer> beans = this.context.getBeansOfType(RedisServer.class);
        assertThat(beans.values()).allMatch(RedisInstance::isActive);
    }

}
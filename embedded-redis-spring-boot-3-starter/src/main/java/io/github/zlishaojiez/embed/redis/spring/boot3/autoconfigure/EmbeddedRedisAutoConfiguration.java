package io.github.zlishaojiez.embed.redis.spring.boot3.autoconfigure;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

import org.redisson.api.RedissonClient;
import org.redisson.spring.starter.RedissonAutoConfigurationV2;
import org.springframework.boot.autoconfigure.AbstractDependsOnBeanFactoryPostProcessor;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration;
import org.springframework.boot.autoconfigure.data.redis.RedisProperties;
import org.springframework.boot.context.properties.ConfigurationPropertiesBindingPostProcessor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;
import org.springframework.test.util.TestSocketUtils;

import redis.embedded.RedisServer;

@AutoConfiguration(before = {
        RedisAutoConfiguration.class,
        RedissonAutoConfigurationV2.class
})
@EnableConfigurationProperties({ RedisProperties.class })
@ConditionalOnClass({ RedissonClient.class })
@Import({
        EmbeddedRedisAutoConfiguration.RedisPropertiesDependsOnBeanFactoryPostProcessor.class
})
public class EmbeddedRedisAutoConfiguration {

    private static final String EMBEDDED_REDIS_PROPERTIES = "embeddedRedisProperties";

    private static final String SPRING_REDIS_PORT = "spring.data.redis.port";

    private static final ThreadLocalRandom RANDOM = ThreadLocalRandom.current();

    @Bean(destroyMethod = "stop")
    public RedisServer redisServer(final ConfigurableApplicationContext context) throws IOException, InterruptedException {
        bindProperties(context);

        final int redisPort = TestSocketUtils.findAvailableTcpPort();
        RedisServer redisServer;

        int retryTimes = 6;

        for (; ; ) {
            try {
                redisServer = EmbeddedRedis.startEmbeddedRedisOnLocalHost(redisPort);
                break;
            } catch (final IOException e) {
                --retryTimes;
                if (retryTimes > 0) {
                    TimeUnit.SECONDS.sleep(RANDOM.nextLong(1, 11));
                } else {
                    throw e;
                }
            }
        }

        final Map<String, Object> map = new HashMap<>(3);
        map.put(SPRING_REDIS_PORT, redisPort);

        final ConfigurableEnvironment env = context.getEnvironment();
        env.getPropertySources().addFirst(new MapPropertySource(EMBEDDED_REDIS_PROPERTIES, map));

        return redisServer;
    }

    private static RedisProperties bindProperties(final ApplicationContext context) {
        final RedisProperties properties = new RedisProperties();
        context.getBean(ConfigurationPropertiesBindingPostProcessor.class)
                .postProcessBeforeInitialization(properties, "");
        return properties;
    }

    /**
     * Post processor to ensure that {@link RedisProperties} beans depend
     * on any {@link RedisServer} beans.
     */
    @ConditionalOnClass({ RedisProperties.class })
    static class RedisPropertiesDependsOnBeanFactoryPostProcessor
            extends AbstractDependsOnBeanFactoryPostProcessor {

        RedisPropertiesDependsOnBeanFactoryPostProcessor() {
            super(RedisProperties.class, RedisServer.class);
        }
    }

}

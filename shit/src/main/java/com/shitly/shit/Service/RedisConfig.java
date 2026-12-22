
package com.shitly.shit.Service;

import com.shitly.shit.Model.Urlstore;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import org.springframework.data.redis.serializer.JacksonJsonRedisSerializer;

@Configuration
public class RedisConfig {

    @Bean
    public RedisTemplate<String, Urlstore> redisTemplate(
            RedisConnectionFactory factory) {

        RedisTemplate<String, Urlstore> template =
                new RedisTemplate<>();

        template.setConnectionFactory(factory);

        template.setKeySerializer(
                new StringRedisSerializer()
        );

        template.setValueSerializer(
                new JacksonJsonRedisSerializer<>(Urlstore.class)
        );

        template.setHashKeySerializer(
                new StringRedisSerializer()
        );

        template.setHashValueSerializer(
                new StringRedisSerializer()
        );

        template.afterPropertiesSet();

        return template;
    }
}

package com.shitly.shit.Service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;

@SpringBootTest 
public class RedisServiceTest {
    @Autowired 
    public RedisTemplate redisTemplate;

    @Test 
    void sendmessage(){
        redisTemplate.opsForValue().set("names", "pranay");
        Object obj=redisTemplate.opsForValue().get("names");
        int a=1;
    }
}

# embedded-redis-spring-boot-3-starter

Embedded Redis for Spring UT.  
It depends on [embedded-redis](https://github.com/codemonstur/embedded-redis).
It will start redis server on a random available port by the EmbeddedRedisAutoConfiguration when you use Redisson with SpringBoot  
No need to handle the redis server lifecycle as the [embedded-redis](https://github.com/codemonstur/embedded-redis)

## Overview

The project can start embedded redis server automatically when you use Redisson with SpringBoot

> - RedisServer is supported
> - RedisCluster isn't supported for now

## Quick Start

### Maven Dependency

 ```xml
 <dependency>
     <groupId>io.github.zlishaojiez</groupId>
     <artifactId>embedded-redis-spring-boot-3-starter</artifactId>
     <version>0.0.3</version>
 </dependency>
```

### Usage

Integragtion with SpringBootTest

   1. Use @SpringBootTest to test all spring context (beans), the embedded redis will start automatically
   2. Use @SpringBootTest with specified classes, you need to specify the RedissonAutoConfigurationV2.class and EmbeddedRedisAutoConfiguration.class 

         e.g.

       ```java
      @SpringBootTest(classes = {RedissonAutoConfigurationV2.class, EmbeddedRedisAutoConfiguration.class, yourTestBean.class})
      public class YourTest {
        // your test code
      }
       ```

### Troubleshooting
If you encounter issues with the embedded Redis server not starting, you can have a look at the [SSL/TLS Troubleshooting](https://github.com/codemonstur/embedded-redis?tab=readme-ov-file#ssltls-troubleshooting)

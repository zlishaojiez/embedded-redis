package io.github.zlishaojiez.embed.redis.spring.boot3.autoconfigure;

import java.io.IOException;
import java.util.Map;

import redis.embedded.RedisServer;
import redis.embedded.core.ExecutableProvider;
import redis.embedded.model.OsArchitecture;

public final class EmbeddedRedis {

    private EmbeddedRedis() {}

    public static RedisServer startEmbeddedRedisOnLocalHost(final int port) throws IOException {
        final RedisServer redisServer = RedisServer.newRedisServer()
                .executableProvider(ExecutableProvider.newFileThenJarResourceProvider(getEmbeddedRedisBinaries()))
                .port(port)
                .setting("bind 127.0.0.1")
                .setting("daemonize no")
                .setting("appendonly no")
                .setting("maxmemory 128M")
                .build();

        redisServer.start();

        return redisServer;
    }

    private static Map<OsArchitecture, String> getEmbeddedRedisBinaries() {
        final Map<OsArchitecture, String> map = ExecutableProvider.newProvidedVersionsMap();
//        map.put(OsArchitecture.UNIX_x86, "/redis-server-2.8.19-32");
//        map.put(OsArchitecture.UNIX_x86_64, "/redis-server-2.8.19");
        map.put(OsArchitecture.WINDOWS_x86, "/redis-server-2.8.19.exe");
        map.put(OsArchitecture.WINDOWS_x86_64, "/redis-server-2.8.19.exe");

        return map;
    }
}

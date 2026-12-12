package com.huahua.common.redis.script;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.util.StreamUtils;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 启动时加载 classpath 下全部 lua 脚本，业务侧按文件名调用。
 */
@Slf4j
public class LuaScriptLoader {

    private final StringRedisTemplate stringRedisTemplate;
    private final org.springframework.context.ApplicationContext applicationContext;
    private final Map<String, DefaultRedisScript<Long>> scripts = new ConcurrentHashMap<>();

    public LuaScriptLoader(StringRedisTemplate stringRedisTemplate,
                           org.springframework.context.ApplicationContext applicationContext) {
        this.stringRedisTemplate = stringRedisTemplate;
        this.applicationContext = applicationContext;
    }

    @PostConstruct
    public void load() throws IOException {
        Resource[] resources = applicationContext.getResources("classpath*:lua/*.lua");
        for (Resource resource : resources) {
            String filename = resource.getFilename();
            if (filename == null || !filename.endsWith(".lua")) {
                continue;
            }
            String name = filename.substring(0, filename.length() - 4);
            try (InputStream inputStream = resource.getInputStream()) {
                String text = StreamUtils.copyToString(inputStream, StandardCharsets.UTF_8);
                DefaultRedisScript<Long> script = new DefaultRedisScript<>();
                script.setScriptText(text);
                script.setResultType(Long.class);
                scripts.put(name, script);
            }
        }
        log.info("已加载 Lua 脚本: {}", scripts.keySet());
    }

    public Long executeLong(String scriptName, List<String> keys, String... args) {
        DefaultRedisScript<Long> script = scripts.get(scriptName);
        if (script == null) {
            throw new IllegalStateException("未找到 Lua 脚本: " + scriptName);
        }
        return stringRedisTemplate.execute(script, keys, (Object[]) args);
    }
}

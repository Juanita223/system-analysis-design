package com.smartaccount.util;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * 本地缓存工具类
 * <p>
 * 提供基于内存的缓存功能，支持过期时间自动清理
 * 使用HashMap作为底层存储，有效期默认30分钟
 * </p>
 *
 * @author SmartAccount Team
 * @version 1.0
 * @since 2024-01-01
 */
public final class CacheUtils {

    private static final Logger logger = LogManager.getLogger(CacheUtils.class);

    /**
     * 默认缓存过期时间（毫秒）- 30分钟
     */
    private static final long DEFAULT_EXPIRY_TIME = 30 * 60 * 1000L;

    /**
     * 缓存清理任务的执行间隔（毫秒）- 5分钟
     */
    private static final long CLEANUP_INTERVAL = 5 * 60 * 1000L;

    /**
     * 缓存存储
     */
    private static final Map<String, CacheEntry> cacheMap = new ConcurrentHashMap<>();

    /**
     * 定时清理任务
     */
    private static final ScheduledExecutorService cleanupExecutor = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread thread = new Thread(r, "Cache-Cleanup-Thread");
        thread.setDaemon(true);
        return thread;
    });

    static {
        // 启动缓存清理任务
        cleanupExecutor.scheduleAtFixedRate(CacheUtils::cleanExpiredEntries,
                CLEANUP_INTERVAL, CLEANUP_INTERVAL, TimeUnit.MILLISECONDS);
        logger.info("Cache cleanup task started with interval: {} ms", CLEANUP_INTERVAL);
    }

    /**
     * 缓存条目类
     */
    private static class CacheEntry {
        private final Object value;
        private final long expiryTime;
        private final long createTime;

        public CacheEntry(Object value, long expiryTime) {
            this.value = value;
            this.expiryTime = expiryTime;
            this.createTime = System.currentTimeMillis();
        }

        public Object getValue() {
            return value;
        }

        public boolean isExpired() {
            return System.currentTimeMillis() > expiryTime;
        }

        public long getExpiryTime() {
            return expiryTime;
        }

        public long getCreateTime() {
            return createTime;
        }
    }

    /**
     * 私有构造函数，防止实例化
     */
    private CacheUtils() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }

    /**
     * 获取缓存值
     *
     * @param key 缓存键
     * @param <T> 值的类型
     * @return 缓存值，如果不存在或已过期则返回null
     */
    @SuppressWarnings("unchecked")
    public static <T> T get(String key) {
        if (key == null) {
            return null;
        }

        CacheEntry entry = cacheMap.get(key);
        if (entry == null) {
            logger.debug("Cache miss for key: {}", key);
            return null;
        }

        if (entry.isExpired()) {
            logger.debug("Cache expired for key: {}", key);
            cacheMap.remove(key);
            return null;
        }

        logger.debug("Cache hit for key: {}", key);
        return (T) entry.getValue();
    }

    /**
     * 存储缓存值
     *
     * @param key   缓存键
     * @param value 缓存值
     * @param <T>   值的类型
     */
    public static <T> void put(String key, T value) {
        put(key, value, DEFAULT_EXPIRY_TIME);
    }

    /**
     * 存储缓存值并指定过期时间
     *
     * @param key        缓存键
     * @param value      缓存值
     * @param expiryTime 过期时间（毫秒）
     * @param <T>        值的类型
     */
    public static <T> void put(String key, T value, long expiryTime) {
        if (key == null) {
            logger.warn("Cache key cannot be null");
            return;
        }

        if (value == null) {
            logger.warn("Cache value cannot be null for key: {}", key);
            return;
        }

        long actualExpiryTime = System.currentTimeMillis() + expiryTime;
        CacheEntry entry = new CacheEntry(value, actualExpiryTime);
        cacheMap.put(key, entry);

        logger.debug("Cache put for key: {}, expiryTime: {} ms", key, expiryTime);
    }

    /**
     * 获取或计算缓存值
     * <p>
     * 如果缓存中存在该键且未过期，则直接返回缓存值；
     * 否则调用Supplier计算新值并存入缓存
     * </p>
     *
     * @param key      缓存键
     * @param supplier 值计算器
     * @param <T>      值的类型
     * @return 缓存值或新计算的值
     */
    public static <T> T getOrCompute(String key, Supplier<T> supplier) {
        return getOrCompute(key, supplier, DEFAULT_EXPIRY_TIME);
    }

    /**
     * 获取或计算缓存值并指定过期时间
     *
     * @param key        缓存键
     * @param supplier   值计算器
     * @param expiryTime 过期时间（毫秒）
     * @param <T>        值的类型
     * @return 缓存值或新计算的值
     */
    public static <T> T getOrCompute(String key, Supplier<T> supplier, long expiryTime) {
        T cachedValue = get(key);
        if (cachedValue != null) {
            return cachedValue;
        }

        T newValue = supplier.get();
        if (newValue != null) {
            put(key, newValue, expiryTime);
        }

        return newValue;
    }

    /**
     * 移除缓存项
     *
     * @param key 缓存键
     * @return 被移除的值，如果不存在则返回null
     */
    @SuppressWarnings("unchecked")
    public static <T> T remove(String key) {
        if (key == null) {
            return null;
        }

        CacheEntry entry = cacheMap.remove(key);
        if (entry != null) {
            logger.debug("Cache removed for key: {}", key);
            return (T) entry.getValue();
        }

        return null;
    }

    /**
     * 清空所有缓存
     */
    public static void clear() {
        int size = cacheMap.size();
        cacheMap.clear();
        logger.info("Cache cleared, removed {} entries", size);
    }

    /**
     * 检查缓存中是否包含指定键
     *
     * @param key 缓存键
     * @return 如果包含且未过期则返回true，否则返回false
     */
    public static boolean containsKey(String key) {
        if (key == null) {
            return false;
        }

        CacheEntry entry = cacheMap.get(key);
        if (entry == null) {
            return false;
        }

        if (entry.isExpired()) {
            cacheMap.remove(key);
            return false;
        }

        return true;
    }

    /**
     * 获取缓存大小
     *
     * @return 缓存中的条目数量
     */
    public static int size() {
        cleanExpiredEntries();
        return cacheMap.size();
    }

    /**
     * 检查缓存是否为空
     *
     * @return 如果缓存为空则返回true，否则返回false
     */
    public static boolean isEmpty() {
        cleanExpiredEntries();
        return cacheMap.isEmpty();
    }

    /**
     * 获取缓存统计信息
     *
     * @return 缓存统计信息
     */
    public static Map<String, Object> getStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("size", cacheMap.size());
        stats.put("expiryTime", DEFAULT_EXPIRY_TIME);
        stats.put("cleanupInterval", CLEANUP_INTERVAL);

        long currentTime = System.currentTimeMillis();
        long expiredCount = cacheMap.values().stream()
                .mapToLong(entry -> entry.isExpired() ? 1 : 0)
                .sum();

        stats.put("expiredCount", expiredCount);

        return stats;
    }

    /**
     * 清理过期的缓存条目
     */
    private static void cleanExpiredEntries() {
        int removedCount = 0;
        for (Map.Entry<String, CacheEntry> entry : cacheMap.entrySet()) {
            if (entry.getValue().isExpired()) {
                cacheMap.remove(entry.getKey());
                removedCount++;
            }
        }

        if (removedCount > 0) {
            logger.debug("Cleaned {} expired cache entries", removedCount);
        }
    }

    /**
     * 关闭缓存工具类
     * <p>
     * 停止清理任务并清空缓存
     * </p>
     */
    public static void shutdown() {
        logger.info("Shutting down cache utility");
        cleanupExecutor.shutdown();
        try {
            if (!cleanupExecutor.awaitTermination(5, TimeUnit.SECONDS)) {
                cleanupExecutor.shutdownNow();
            }
        } catch (InterruptedException e) {
            cleanupExecutor.shutdownNow();
            Thread.currentThread().interrupt();
        }
        clear();
    }

    /**
     * 获取缓存键的前缀
     *
     * @param prefix 前缀字符串
     * @return 带前缀的缓存键
     */
    public static String getKeyWithPrefix(String prefix, Object... parts) {
        StringBuilder stringBuilder = new StringBuilder(prefix);
        for (Object part : parts) {
            stringBuilder.append(":").append(part);
        }
        return stringBuilder.toString();
    }

    /**
     * 预热缓存
     * <p>
     * 批量加载常用数据到缓存中
     * </p>
     *
     * @param supplierMap 键和值计算器的映射
     */
    public static void warmUp(Map<String, Supplier<?>> supplierMap) {
        logger.info("Starting cache warm-up for {} entries", supplierMap.size());
        int loadedCount = 0;

        for (Map.Entry<String, Supplier<?>> entry : supplierMap.entrySet()) {
            try {
                Object value = entry.getValue().get();
                if (value != null) {
                    put(entry.getKey(), value);
                    loadedCount++;
                }
            } catch (Exception e) {
                logger.error("Failed to warm-up cache for key: {}", entry.getKey(), e);
            }
        }

        logger.info("Cache warm-up completed, loaded {} entries", loadedCount);
    }
}
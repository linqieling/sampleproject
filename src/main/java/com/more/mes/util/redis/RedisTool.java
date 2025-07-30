package com.more.mes.util.redis;
import java.util.Arrays;
import java.util.Collections; 

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;

import com.more.fw.common.tools.ClassKit;
import com.more.fw.common.tools.StrKit;

/**
 * Redis操作相关工具类
 * 
 * @author linkz
 * @date 2023-12-25
 */
public class  RedisTool {
  private static final String GET_BEAN_METHOD = "com.more.fw.core.context.ApplicationContextRegister.getBean";

	private static Log log = LogFactory.getLog(RedisTool.class);

	private static RedisConnectionFactory connectionFactory = null;

	private static RedisTemplate<String, Object> redisTemplate = null;

	static {
		try {
			redisTemplate = ClassKit.invoke(GET_BEAN_METHOD, new Object[] { "extRedisTemplate" });
		
			connectionFactory = ClassKit.invoke(GET_BEAN_METHOD, new Object[] { "extRedisConnectionFactory" });
		} catch (Throwable ex) {
			log.error("RedisTool初始化失败", ex);
		}

	}

	private RedisTool() {

	}

	/**
	 * 获取redis连接
	 * 
	 * @return redis连接
	 */
	public static RedisConnection getConnection() {
		assertRedisConnectionFactory(connectionFactory);
		return connectionFactory.getConnection();
	}

	/**
	 * 对key对应的value进行加1，不存在key时则默认初始值为0
	 * 
	 * @param key redis中的key
	 * @return 自增后的值
	 */
	public static long incrby(String key) {
		return incrby(key, 1);
	}

	/**
	 * 对key对应的value进行累加，不存在key时则默认初始值为0
	 * 
	 * @param key            redis中的key
	 * @param incrementValue 每次累加的值
	 * @return 自增后的值
	 */
	public static long incrby(String key, long incrementValue) {
		assertRedisTemplate(redisTemplate);
		Long value = redisTemplate.opsForValue().increment(key, incrementValue);
		return value == null ? 0 : value;
	}
	
	/**
	 * 对key对应的value进行赋值
	 * @param key
	 * @param incrementValue
	 */
	public static void setLong(String key, long incrementValue) {
		assertRedisTemplate(redisTemplate);
		if(exists(key)) {
			deleteKeys(key);
			redisTemplate.opsForValue().increment(key,incrementValue);
		 
		}
		
	}
	
	/**
	 * 对key对应的value进行赋值
	 * @param key
	 * @param incrementValue
	 */
	public static void set(String key, String val) {
		assertRedisTemplate(redisTemplate);
		if(exists(key)) {
			deleteKeys(key);
		}
		redisTemplate.opsForValue().set(key, val);
	}
	
	/**
	 * 对key对应的value进行赋值
	 * @param key
	 * @param incrementValue
	 */
	public static void setList(String key, String val) {
		assertRedisTemplate(redisTemplate);
		redisTemplate.opsForSet().add(key,val);
	}
	
	
	
	/**
	 * 删除key
	 * 
	 * @param keys key数组
	 * @return 被删除key的个数
	 */
	public static long deleteKeys(String... keys) {
		assertRedisTemplate(redisTemplate);
		return redisTemplate.delete(Arrays.asList(keys));
	}
	
	public static String getString(String key) {
		assertRedisTemplate(redisTemplate);
		if(exists(key)) {
			String res = StrKit.toString(redisTemplate.opsForValue().get(key));
			return res;
		}else {
			return null;
		}
	}
	
	
	/**
	 * 判断key是否存在
	 * 
	 * @param key key
	 * @return true存在；false不存在
	 */
	public static boolean exists(String key) {
		return redisTemplate.countExistingKeys(Collections.singleton(key)) > 0;
	}
	
	
	
	/**
	 * 获取RedisTemplate
	 * 
	 * @return RedisTemplate对象
	 */
	public static RedisTemplate<String, Object> getRedisTemplate() {
		return redisTemplate;
	}

	private static void assertRedisTemplate(RedisTemplate<?, ?> redisTemplate) {
		assertNotNull(redisTemplate, "RedisTemplate is null.");
	}

	private static void assertRedisConnectionFactory(RedisConnectionFactory redisConnectionFactory) {
		assertNotNull(redisConnectionFactory, "RedisConnectionFactory is null.");
	}

	private static void assertNotNull(Object obj, String message) {
		if (obj == null) {
			throw new UnsupportedOperationException(message);
		}
	}
}

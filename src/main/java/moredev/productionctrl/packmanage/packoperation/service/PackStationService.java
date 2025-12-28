package moredev.productionctrl.packmanage.packoperation.service;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.google.common.util.concurrent.RateLimiter;
import moredev.productionctrl.packmanage.packoperation.dao.PackSnInfoDao;
import moredev.productionctrl.packmanage.packoperation.dao.PackStationDao;
import moredev.productionctrl.packmanage.packtacticsset.model.entity.PackTacticsInfo;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

/**
 * 产品包装服务层（核心优化层）
 * @author 优化后
 * @date 2025-12-26
 */
@Service
public class PackStationService {
    private static final Log log = LogFactory.getLog(PackStationService.class);

    // 本地缓存（缓存高频查询的包装策略、条码规则等，过期时间10分钟）
    private Cache<String, PackTacticsInfo> tacticsCache;
    private Cache<String, Map<String, Object>> containerRuleCache;

    // 限流（按操作类型区分，比全局限流更合理）
    private final RateLimiter snGenLimiter = RateLimiter.create(20.0); // SN生成限流：20QPS
    private final RateLimiter containerLimiter = RateLimiter.create(15.0); // 容器操作限流：15QPS

    // 锁集合（非静态，避免类加载时初始化，且仅用于写操作）
    private final Map<String, ReentrantLock> lockMap = new ConcurrentHashMap<>();

    @Resource
    private PackStationDao packStationDao;
    @Resource
    private PackSnInfoDao packSnInfoDao;

    /**
     * 初始化缓存
     */
    @PostConstruct
    public void initCache() {
        // 包装策略缓存：最大容量1000，过期时间10分钟
        tacticsCache = Caffeine.newBuilder()
                .maximumSize(1000)
                .expireAfterWrite(10, TimeUnit.MINUTES)
                .build();

        // 容器规则缓存：最大容量2000，过期时间5分钟
        containerRuleCache = Caffeine.newBuilder()
                .maximumSize(2000)
                .expireAfterWrite(5, TimeUnit.MINUTES)
                .build();
    }

    /**
     * 包装逻辑校验并过站（核心方法）
     * @param map 请求参数
     * @return 处理结果
     */
    public Object savePack(Map<String, Object> map) {
        // 1. 参数校验（前置）
        if (map == null || map.isEmpty()) {
            return packStationDao.buildFailResult("400", "必传参数为空");
        }

        // 2. 限流控制（按操作类型）
        String addType = (String) map.get("addType");
        RateLimiter currentLimiter = getLimiterByAddType(addType);
        if (!currentLimiter.tryAcquire(1, 500, TimeUnit.MILLISECONDS)) { // 500ms超时
            return packStationDao.buildFailResult("429", "系统繁忙，请稍后重试（超时500ms）");
        }

        // 3. 获取锁（仅对写操作加锁，锁粒度：tacticsId + moNumber + 操作类型）
        String tacticsId = (String) map.get("tacticsCode");
        String moNumber = (String) map.get("moNumber");
        String lockKey = String.format("PACK_%s_%s_%s",
                StringUtils.defaultString(tacticsId, "NO_TACTICS"),
                StringUtils.defaultString(moNumber, "NO_MO"),
                StringUtils.defaultString(addType, "NO_TYPE"));
        ReentrantLock lock = lockMap.computeIfAbsent(lockKey, k -> new ReentrantLock(true));
        lock.lock();

        try {
            // 4. 核心业务处理（查询逻辑在事务外，写逻辑在事务内）
            return packStationDao.doSavePack(map, tacticsCache, containerRuleCache);
        } catch (Exception e) {
            log.error("[产品包装过站] 处理失败：", e);
            return packStationDao.buildFailResult("500", "过站失败：" + e.getMessage());
        } finally {
            // 确保锁释放
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
            // 移除长时间未使用的锁（避免内存泄漏）
            cleanUnusedLocks();
        }
    }

    /**
     * 根据操作类型获取对应的限流器
     * @param addType 操作类型
     * @return 限流器
     */
    private RateLimiter getLimiterByAddType(String addType) {
        switch (addType) {
            case "1": // 产品SN回车新增
            case "3": // 库内包装
                return snGenLimiter;
            case "2": // 自定义容器新增
            case "4": // 车间包装
            case "5": // 其他容器操作
                return containerLimiter;
            default:
                return snGenLimiter;
        }
    }

    /**
     * 清理未使用的锁（每100次请求清理一次，避免内存泄漏）
     */
    private void cleanUnusedLocks() {
        if (lockMap.size() > 100 && new Random().nextInt(100) == 0) {
            lockMap.entrySet().removeIf(entry -> {
                ReentrantLock lock = entry.getValue();
                return !lock.hasQueuedThreads() && !lock.isLocked();
            });
        }
    }

    // ---------------------- 声明式事务方法（仅对写操作加事务） ----------------------
    /**
     * 创建容器SN（事务内执行）
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public Object createBoxSnInTx(Map<String, Object> params) {
        return packStationDao.createBoxSnInTx(params);
    }

    /**
     * 保存包装信息（事务内执行）
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public Object savePackInfoInTx(Map<String, Object> params) {
        return packStationDao.savePackInfoInTx(params);
    }

    /**
     * 更新容器数量（事务内执行）
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public int updateContainerQtyInTx(String dataAuth, String boxSn, int qty) {
        return packSnInfoDao.updateBoxQtyByBoxSn(dataAuth, boxSn, String.valueOf(qty));
    }
}
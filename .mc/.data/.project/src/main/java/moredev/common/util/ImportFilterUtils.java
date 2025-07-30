package moredev.common.util;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.validation.constraints.NotNull;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.api.enums.BloomFilterType;
import com.more.fw.api.hash.BloomFilter;
import com.more.fw.common.tools.CollKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.sdk.util.BloomFilterUtil;

import cn.hutool.core.util.ArrayUtil;

/**
 * 导入判重筛选器工具类 -> 使用布隆过滤器,
 * 判断导入Excel和数据库数据是否重复,
 * 针对单个字段重复的判断,
 * <p>注意：该工具类执行判重后会抛出异常，需在调用处自行处理事务回滚。
 * 平台在导入配置时可选择开启异常回滚机制。</p>
 *
 * @author ztf
 * @date 2024/03/14
 */
public class ImportFilterUtils implements AutoCloseable{

    private final Logger LOGGER = LoggerFactory.getLogger(ImportFilterUtils.class);

    // 布隆过滤器->数据库 key
    private String bloomFilterDbKey;

    // 布隆过滤器->Excel表格 key
    private String bloomFilterExcelKey;

    // 布隆过滤器->数据库
    private final BloomFilter bloomFilterDb;

    // 布隆过滤器->Excel表格
    private final BloomFilter bloomFilterExcel;

    // 数据库重复
    private final Set<String> dbRepeatedSet = new HashSet<>();

    // Excel重复
    private final Set<String> excelRepeatedSet = new HashSet<>();


    /**
     * 功能描述：构造器,初始化工具类
     *
     * @param bloomKey     bloom键
     * @param filterDbList 筛选器数据库列表
     * @author ztf
     * @date 2024/03/14
     */
    public ImportFilterUtils(@NotNull String bloomKey, List<String> filterDbList) {
        // 1.初始化key
        // 布隆过滤器->数据库 key
        bloomFilterDbKey = bloomKey + "BloomFilterDbKey" + IdKit.fastSimpleUUID();

        // 布隆过滤器->Excel表格 key
        bloomFilterExcelKey = bloomKey + "BloomFilterExcelKey" + IdKit.fastSimpleUUID();
        // 2.初始化布隆过滤器
        bloomFilterDb = BloomFilterUtil.create(bloomFilterDbKey, BloomFilterType.STAND_ALONE, 100_0000);
        bloomFilterExcel = BloomFilterUtil.create(bloomFilterExcelKey, BloomFilterType.STAND_ALONE, 100_0000);
        if (CollKit.isNotEmpty(filterDbList)) {
            bloomFilterDb.putAll(ArrayUtil.toArray(filterDbList, String.class));
        }
        LOGGER.error("构造器,初始化工具类--{}--", bloomKey);
    }

    /**
     * 功能描述：判断与数据库是否重复,
     * 重复->添加到Set(用于最后输出所有重复)
     *
     * @param item 项目
     * @return boolean
     * @author ztf
     * @date 2024/03/14
     */
    public boolean mightContainInDbBloom(String item) {
        if (bloomFilterDb.mightContain(item)) {
            dbRepeatedSet.add(item);
            return true;
        }
        return false;
    }

    /**
     * 功能描述：判断与Excel是否重复
     * 重复->添加到Set(用于最后输出所有重复)
     * 不重复->添加到Excel布隆过滤器
     *
     * @param item 项目
     * @return boolean
     * @author ztf
     * @date 2024/03/14
     */
    public boolean mightContainInExcelBloom(String item) {
        if (bloomFilterExcel.mightContain(item)) {
            excelRepeatedSet.add(item);
            return true;
        }
        bloomFilterExcel.put(item);
        return false;
    }

    /**
     * 功能描述：判断是否重复,集成Excel和数据库判断
     *
     * @param item 项目
     * @author ztf
     * @date 2024/03/14
     */
    public void mightContain(String item) {
        if (bloomFilterExcel.mightContain(item)) {
            excelRepeatedSet.add(item);
        }
        bloomFilterExcel.put(item);
        if (bloomFilterDb.mightContain(item)) {
            dbRepeatedSet.add(item);
        }
    }

    /**
     * 功能描述：添加到数据库布隆过滤器
     *
     * @param items 项目
     * @return boolean
     * @author ztf
     * @date 2024/03/14
     */
    public boolean addToDbBloom(String... items) {
        if (null == items || items.length == 0) {
            return false;
        }
        return bloomFilterDb.putAll(items);
    }

    /**
     * 功能描述：添加到Excel布隆过滤器
     *
     * @param items 项目
     * @return boolean
     * @author ztf
     * @date 2024/03/14
     */
    public boolean addToExcelBloom(String... items) {
        if (null == items || items.length == 0) {
            return false;
        }
        return bloomFilterExcel.putAll(items);
    }

    /**
     * 功能描述：输出与数据库重复的元素
     * 以,为分隔,如:"1,2,3"
     *
     * @return {@link String }
     * @author ztf
     * @date 2024/03/14
     */
    public String outputDuplicateInDb() {
        if (CollKit.isNotEmpty(dbRepeatedSet)) {
            return String.join(",", dbRepeatedSet);
        }
        return "";
    }

    /**
     * 功能描述：输出与Excel重复的元素
     * 以,为分隔,如:"1,2,3"
     *
     * @return {@link String }
     * @author ztf
     * @date 2024/03/14
     */
    public String outputDuplicateInExcel() {
        if (CollKit.isNotEmpty(excelRepeatedSet)) {
            return String.join(",", excelRepeatedSet);
        }
        return "";
    }

    /**
     * 功能描述：输出与重复的元素,
     * 以,为分隔,如:"1,2,3",
     * 优先级 Excel > 数据库
     *
     * @return {@link String }
     * @author ztf
     * @date 2024/03/14
     */
    public String outputDuplicate() {
        if (CollKit.isNotEmpty(excelRepeatedSet)) {
            return String.join(",", excelRepeatedSet);
        } else if (CollKit.isNotEmpty(dbRepeatedSet)) {
            return String.join(",", dbRepeatedSet);
        }
        return "";
    }

    /**
     * 功能描述：使用实例后注意销毁布隆过滤器
     *
     * @author ztf
     * @date 2024/03/14
     */
    @Override
    public void close() throws Exception {
        if (null != bloomFilterDb) {
            bloomFilterDb.destroy();
        }
        if (null != bloomFilterExcel) {
            bloomFilterExcel.destroy();
        }
        dbRepeatedSet.clear();
        excelRepeatedSet.clear();
        LOGGER.error("使用实例后销毁----");

    }
}

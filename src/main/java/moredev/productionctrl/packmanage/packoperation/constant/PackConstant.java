package moredev.productionctrl.packmanage.packoperation.constant;

import org.apache.commons.lang3.StringUtils;

/**
 * 包装业务常量
 */
public class PackConstant {
    // 操作类型
    public static final String ADD_TYPE_1 = "1"; // 产品SN回车新增
    public static final String ADD_TYPE_2 = "2"; // 自定义容器新增
    public static final String ADD_TYPE_3 = "3"; // 库内包装
    public static final String ADD_TYPE_4 = "4"; // 车间包装
    public static final String ADD_TYPE_5 = "5"; // 其他自定义容器

    // 结果状态
    public static final String RESULT_OK = "OK";
    public static final String RESULT_NG = "NG";

    // 容器状态
    public static final String CONTAINER_FLAG_UNCLOSED = "0"; // 未关结
    public static final String CONTAINER_FLAG_CLOSED = "1"; // 已关结

    // 混单包装
    public static final String MIX_PACK_Y = "Y";
    public static final String MIX_PACK_N = "N";

    // 默认层级
    public static final String DEFAULT_LEVEL = "4";
    public static final String MIN_LEVEL = "1";

    // 缓存过期时间（分钟）
    public static final int CACHE_EXPIRE_MINUTES = 10;

    /**
     * 空值安全转换为字符串
     */
    public static String safeToString(Object obj) {
        return obj == null ? StringUtils.EMPTY : obj.toString().trim();
    }
}
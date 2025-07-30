package moredev.common.util;

import com.more.fw.common.enums.MapKeyCaseEnum;
import com.more.fw.common.tools.CollKit;
import com.more.fw.common.tools.MapKit;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * MapList工具类
 *
 * @author ztf
 * @date 2024/03/04
 */
public class MapListKit {

    /**
     * 将给定的mapList中的每个map的key进行大小写转换，返回转换后的mapList
     * ztf 2024年1月26日
     *
     * @param mapList  需要转换的map列表
     * @param caseEnum 转换类型，可选值为大写、小写
     * @param <V>      map中value的类型
     * @return 转换后的mapList
     */
    public static <V> List<Map<String, V>> convertMapListKey(List<Map<String, V>> mapList, MapKeyCaseEnum caseEnum) {
        if (CollKit.isEmpty(mapList)) {
            return mapList;
        }

        List<Map<String, V>> convertedList = new ArrayList<>();
        for (Map<String, V> map : mapList) {
            Map<String, V> convertedMap = MapKit.convertMapKey(map, caseEnum);
            convertedList.add(convertedMap);
        }
        return convertedList;
    }

}

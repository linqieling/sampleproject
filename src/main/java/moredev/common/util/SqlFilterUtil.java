package moredev.common.util;



import java.util.ArrayList;
import java.util.List;

import com.more.fw.api.buss.wisform.core.query.SqlFilter;
import com.more.fw.common.tools.CollKit;
import com.more.fw.sdk.sql.SqlFilterBuilder;

import cn.hutool.core.util.StrUtil;





/**
 * 
 * @ClassName: SqlFilterUtil
 * @Description:用于平台查询handler二开，拼接查询条件
 * @author panshaoping
 * @date 2023-10-19 14:01:41
 */
public class SqlFilterUtil {
	private SqlFilter sqlFilter;

    private SqlFilterUtil() {
    	sqlFilter = SqlFilterBuilder.create();
    }
    
    public static SqlFilterUtil create() {
        return new SqlFilterUtil();
    }

    /**
     * 
     * @MethodName: matchCondition
     * @Description:通过查询条件做对应查询操作拼接， 查询条件eq，neq，isNull，isNotNull，lt，lte，gt，gte，notIn，leftLike，rightLike，like
     * @author panshaoping
     * @date 2023-10-19 14:12:28
     * @param condition 查询条件
     * @param field 字段
     * @param value 值
     * @return SqlFilterUtil 返回对象，用于getSqlCondition()获取最终条件
     */
    public SqlFilterUtil matchCondition(String condition, String fieldName, Object value) {
        switch (condition) {
            case "eq":
            	sqlFilter.eq(fieldName, value);
                break;
            case "neq":
            	sqlFilter.neq(fieldName, value);
                break;
            case "isNull":
            	sqlFilter.isNull(fieldName);
                break;
            case "isNotNull":
            	sqlFilter.isNotNull(fieldName);
                break;
            case "lt":
            	sqlFilter.lt(fieldName, value);
                break;
            case "lte":
            	sqlFilter.lte(fieldName, value);
                break;
            case "gt":
            	sqlFilter.gt(fieldName, value);
                break;
            case "gte":
            	sqlFilter.gte(fieldName, value);
                break;
            case "in":
            	List list = (ArrayList)value;
            	sqlFilter.in(fieldName,CollKit.newArrayList(list));
                break;
            case "notIn":
            	List list2 = (ArrayList)value;
            	sqlFilter.notIn(fieldName,CollKit.newArrayList(list2));
                break;
            case "leftLike":
            	sqlFilter.leftLike(fieldName, value.toString());
                break;
            case "rightLike":
            	sqlFilter.rightLike(fieldName, value.toString());
                break;
            case "like":
            	sqlFilter.like(fieldName, value.toString());
                break;
		case "contain":
			sqlFilter.like(fieldName, value.toString());
			break;
            default:
                throw new IllegalArgumentException("Invalid condition: " + condition);
        }
        return this;
    }

    /**
     * 
     * @MethodName: getSqlWhere
     * @Description:获取最终sqlWhere
     * @author panshaoping
     * @date 2023-10-20 11:27:16
     * @return
     */
    public String getSqlWhere() {
        return sqlFilter.buildWhereSql();
    }
    /**
     * 
     * @MethodName: getValueAfterPound
     * @Description:获取字符串中 # 后面的值
     * @author panshaoping
     * @date 2023-10-19 17:35:30
     * @param str
     * @return # 后面的值,没有则返回空字符串
     */
    public  String getValueAfterPound(String str) {
        int index = str.indexOf('#');
        if (index >= 0 && index + 1 < str.length()) {
            return str.substring(index + 1);
        } else {
            return "";
        }
    }
    /**
     * 
     * @MethodName: wrapWithParenthesesAndQuotes
     * @Description:用于 in 操作 
     * @author panshaoping
     * @date 2023-10-23 11:22:35
     * @param list
     * @return 
     */
    public  String wrapWithParenthesesAndQuotes(List<String> list) {
    	if (list == null || list.isEmpty()) {
            return "''";
        }
        StringBuilder sb = new StringBuilder();
        for (String value : list) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(StrUtil.format("'{}'", value));
        }
        return StrUtil.format("{}", sb.toString());
    }


}
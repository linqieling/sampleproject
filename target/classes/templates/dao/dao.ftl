<#if package_name?? && package_name != "">
package ${package_name};
</#if>

import com.more.fw.sdk.mvc.dao.BaseDao;
<#if imports?exists>
	<#list imports as importName>
import ${importName};
	</#list>
</#if>

/**
 * 描述：${table_annotation}Dao接口
 * @author ${author}
 * ${date}
 */
public interface ${model_name}Dao extends BaseDao<${model_name}> {

}
<#if package_name?? && package_name != "">
package ${package_name};
</#if>

import com.more.fw.sdk.mvc.service.BaseService;
<#if imports?exists>
	<#list imports as importName>
import ${importName};
	</#list>
</#if>

/**
 * 描述：${table_annotation}Service接口
 *
 * @author ${author}
 * ${date}
 */
public interface ${model_name}Service extends BaseService<${model_name}> {

}
<#if package_name?? && package_name != "">
package ${package_name};
</#if>

import com.more.fw.sdk.mvc.service.impl.BaseServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
<#if imports?exists>
	<#list imports as importName>
import ${importName};
	</#list>
</#if>

/**
 * 描述：${table_annotation}Service接口实现类
 *
 * @author ${author}
 * ${date}
 */
@Service
public class ${model_name}ServiceImpl extends BaseServiceImpl<${model_name}> implements ${model_name}Service {

    @Autowired
    private ${model_name}Dao ${un_model_name}Dao;

}
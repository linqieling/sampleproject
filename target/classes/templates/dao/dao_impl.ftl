<#if package_name?? && package_name != "">
package ${package_name};
</#if>

import com.more.fw.api.orm.DaoSupport;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.dao.impl.BaseDaoImpl;
import org.springframework.stereotype.Repository;
<#if imports?exists>
	<#list imports as importName>
import ${importName};
	</#list>
</#if>

/**
 * 描述：${table_annotation}Dao接口实现类
 * @author ${author}
 * ${date}
 */
@Repository
public class ${model_name}DaoImpl extends BaseDaoImpl<${model_name}> implements ${model_name}Dao {

    protected final DaoSupport daoSupport = ServiceFacade.getDaoSupport();

}
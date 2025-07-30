<#if package_name?? && package_name != "">
package ${package_name};
</#if>

import com.fasterxml.jackson.annotation.JsonProperty;
<#if orm_type=='1'>
import com.more.fw.api.orm.annotation.Table;
</#if>
<#if orm_type=='0'>
import com.more.fw.api.orm.annotation.BussVirtualTable;
</#if>
<#if dataVersion?? && dataVersion>
import com.more.fw.api.orm.annotation.DataVersion;
</#if>

<#if imports?exists>
	<#list imports as importName>
import ${importName};
	</#list>
</#if>

/**
 * 描述：${table_annotation}模型
 * @author ${author}
 * ${date}
 */
<#if orm_type=='1'>
@Table("${table_name}")
</#if>
<#if orm_type=='0'>
@BussVirtualTable
</#if >
<#if dataVersion?? && dataVersion>
@DataVersion
</#if>
public class ${model_name}<#if extends?exists> extends ${extends}</#if><#if implements?exists> implements ${implements}</#if> {

<#if model_column?exists>
	<#list model_column as model>
	<#if model.columnComment??>
	/**
	* ${model.columnComment!}
	*/
	</#if>
	<#if model.colScene == '0'>
	@Column(name = "${model.columnName}"${model.primaryKey?string(", pk = true","")}${model.hasDefaultValue?string(", defaultValue = ${model.defaultValue}","")}${(model.columnName == 'CREATE_TIME')?string(", setTimeWhenInsert = true", "")}${(model.columnName == 'EDIT_TIME')?string(", setTimeWhenUpdate = true", "")})
	@JsonProperty("${model.javaProperty?uncap_first}")
	private ${model.jdbcType} ${model.javaProperty?uncap_first};
	</#if>
	<#if model.colScene == '1'>
	@BussVirtualColumn(alias = "${model.columnName}")
	@JsonProperty("${model.javaProperty?uncap_first}")
	private ${model.jdbcType} ${model.javaProperty?uncap_first};
	</#if>
	<#if model.colScene == '2'>
	@Transient
	@JsonProperty("${model.javaProperty?uncap_first}")
	private ${model.jdbcType} ${model.javaProperty?uncap_first};
	</#if>
	</#list>
</#if>

<#if model_column?exists>
<#list model_column as model>
	<#if model.colScene == '0'>
		<#if model.isSysDomainField()>
	@Override
		</#if>
	</#if>
	public ${model.jdbcType} get${model.javaProperty}() {
		return this.${model.javaProperty?uncap_first};
	}

	<#if model.colScene == '0'>
		<#if model.isSysDomainField()>
	@Override
		</#if>
	</#if>
	public void set${model.javaProperty}(${model.jdbcType} ${model.javaProperty?uncap_first}) {
		this.${model.javaProperty?uncap_first} = ${model.javaProperty?uncap_first};
	}

</#list>
</#if>

}
package moredev.wmsinfo.wmsmanage.allot.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：调拨单跨组织机构虚拟表模型
* @author chs
* 2023-04-06
*/
@BussVirtualTable
@DataVersion
public class ViewAllotCrossOrganization   {

	/**
	* 跨组织机构
	*/
	@BussVirtualColumn(alias = "DOC_DATA_AUTH")
	@JsonProperty("docDataAuth")
	private String docDataAuth;
	/**
	* 组织机构
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* 单据类型
	*/
	@BussVirtualColumn(alias = "DOC_TYPE_SN")
	@JsonProperty("docTypeSn")
	private String docTypeSn;
	/**
	* 组织机构名称
	*/
	@BussVirtualColumn(alias = "NAME")
	@JsonProperty("name")
	private String name;

	public String getDocDataAuth() {
		return this.docDataAuth;
	}

	public void setDocDataAuth(String docDataAuth) {
		this.docDataAuth = docDataAuth;
	}

	public String getDataAuth() {
		return this.dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public String getDocTypeSn() {
		return this.docTypeSn;
	}

	public void setDocTypeSn(String docTypeSn) {
		this.docTypeSn = docTypeSn;
	}

	public String getName() {
		return this.name;
	}

	public void setName(String name) {
		this.name = name;
	}


}
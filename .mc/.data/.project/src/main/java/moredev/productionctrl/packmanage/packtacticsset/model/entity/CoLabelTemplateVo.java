package moredev.productionctrl.packmanage.packtacticsset.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：标签模板虚拟表模型
* @author yly
* 2023-06-14
*/
@BussVirtualTable
@DataVersion
public class CoLabelTemplateVo   {

	/**
	* 模板ID
	*/
	@BussVirtualColumn(alias = "ID")
	@JsonProperty("id")
	private String id;
	/**
	* 组织机构
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* 标签名称
	*/
	@BussVirtualColumn(alias = "LABEL_NAME")
	@JsonProperty("labelName")
	private String labelName;
	/**
	* 状态
	*/
	@BussVirtualColumn(alias = "STATUS")
	@JsonProperty("status")
	private String status;
	/**
	* 模板类型
	*/
	@BussVirtualColumn(alias = "LABEL_TYPE")
	@JsonProperty("labelType")
	private String labelType;
	/**
	* 模板分类
	*/
	@BussVirtualColumn(alias = "LABEL_SORT")
	@JsonProperty("labelSort")
	private String labelSort;
	/**
	* 模板分类数据字典值
	*/
	@BussVirtualColumn(alias = "LABEL_SORT_NAME")
	@JsonProperty("labelSortName")
	private String labelSortName;

	public String getId() {
		return this.id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getDataAuth() {
		return this.dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public String getLabelName() {
		return this.labelName;
	}

	public void setLabelName(String labelName) {
		this.labelName = labelName;
	}

	public String getStatus() {
		return this.status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getLabelType() {
		return this.labelType;
	}

	public void setLabelType(String labelType) {
		this.labelType = labelType;
	}

	public String getLabelSort() {
		return this.labelSort;
	}

	public void setLabelSort(String labelSort) {
		this.labelSort = labelSort;
	}

	public String getLabelSortName() {
		return this.labelSortName;
	}

	public void setLabelSortName(String labelSortName) {
		this.labelSortName = labelSortName;
	}


}
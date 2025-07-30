package moredev.qmsinfo.qualityrestriction.model.form;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;

import moredev.qmsinfo.qualityrestriction.model.entity.QmInspectInfo;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：PM_检验单信息模型
* @author wx
* 2023-02-27
*/
@Table("T_QM_INSPECT_INFO")
public class QmInspectInfo20221103105259  extends QmInspectInfo   {

	/**
	* NAME4
	*/
	@BussVirtualColumn(alias = "NAME4")
	@JsonProperty("name4")
	private java.lang.Object name4;
	/**
	* ITEM_CODE1
	*/
	@BussVirtualColumn(alias = "ITEM_CODE1")
	@JsonProperty("itemCode1")
	private java.lang.Object itemCode1;
	/**
	* CREATENAME
	*/
	@BussVirtualColumn(alias = "CREATENAME")
	@JsonProperty("createname")
	private java.lang.Object createname;
	/**
	* CONFIG_NAME
	*/
	@BussVirtualColumn(alias = "CONFIG_NAME")
	@JsonProperty("configName")
	private java.lang.Object configName;
	/**
	* AUDITNAME
	*/
	@BussVirtualColumn(alias = "AUDITNAME")
	@JsonProperty("auditname")
	private java.lang.Object auditname;
	/**
	* ITEM_CODE
	*/
	@BussVirtualColumn(alias = "ITEM_CODE")
	@JsonProperty("itemCode")
	private java.lang.Object itemCode;
	/**
	* ITEMCODE
	*/
	@BussVirtualColumn(alias = "ITEMCODE")
	@JsonProperty("itemcode")
	private java.lang.Object itemcode;
	/**
	* NAME2
	*/
	@BussVirtualColumn(alias = "NAME2")
	@JsonProperty("name2")
	private java.lang.Object name2;

	public java.lang.Object getName4() {
		return this.name4;
	}

	public void setName4(java.lang.Object name4) {
		this.name4 = name4;
	}

	public java.lang.Object getItemCode1() {
		return this.itemCode1;
	}

	public void setItemCode1(java.lang.Object itemCode1) {
		this.itemCode1 = itemCode1;
	}

	public java.lang.Object getCreatename() {
		return this.createname;
	}

	public void setCreatename(java.lang.Object createname) {
		this.createname = createname;
	}

	public java.lang.Object getConfigName() {
		return this.configName;
	}

	public void setConfigName(java.lang.Object configName) {
		this.configName = configName;
	}

	public java.lang.Object getAuditname() {
		return this.auditname;
	}

	public void setAuditname(java.lang.Object auditname) {
		this.auditname = auditname;
	}

	public java.lang.Object getItemCode() {
		return this.itemCode;
	}

	public void setItemCode(java.lang.Object itemCode) {
		this.itemCode = itemCode;
	}

	public java.lang.Object getItemcode() {
		return this.itemcode;
	}

	public void setItemcode(java.lang.Object itemcode) {
		this.itemcode = itemcode;
	}

	public java.lang.Object getName2() {
		return this.name2;
	}

	public void setName2(java.lang.Object name2) {
		this.name2 = name2;
	}


}
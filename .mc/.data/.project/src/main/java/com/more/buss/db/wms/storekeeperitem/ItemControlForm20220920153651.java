package com.more.buss.db.wms.storekeeperitem;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;

import com.more.fw.api.orm.annotation.BussVirtualColumn;
import com.more.buss.db.wms.storekeeperitem.ItemControl;

/**
* 描述：PM-库管员物料管控信息模型
* @author htz
* 2023-01-03
*/
@Table("T_WMS_ITEM_CONTROL")
public class ItemControlForm20220920153651  extends ItemControl   {

	/**
	* STOERNAME
	*/
	@BussVirtualColumn(alias = "STOERNAME")
	@JsonProperty("stoername")
	private java.lang.Object stoername;
	/**
	* NAME2
	*/
	@BussVirtualColumn(alias = "NAME2")
	@JsonProperty("name2")
	private java.lang.Object name2;

	public java.lang.Object getStoername() {
		return this.stoername;
	}

	public void setStoername(java.lang.Object stoername) {
		this.stoername = stoername;
	}

	public java.lang.Object getName2() {
		return this.name2;
	}

	public void setName2(java.lang.Object name2) {
		this.name2 = name2;
	}


}
package moredev.productionctrl.productioncontrol.wipstoptime.model.form;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;

import moredev.productionctrl.productioncontrol.wipstoptime.model.entity.WipStopTimeInfo;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：线体无效时间信息模型
* @author yhp
* 2023-04-24
*/
@Table("T_WIP_STOP_TIME_INFO")
public class WipStopTimeInfo20230419151441  extends WipStopTimeInfo   {

	/**
	* name3
	*/
	@BussVirtualColumn(alias = "name3")
	@JsonProperty("name3")
	private java.lang.Object name3;
	/**
	* name
	*/
	@BussVirtualColumn(alias = "name")
	@JsonProperty("name")
	private java.lang.Object name;
	/**
	* name2
	*/
	@BussVirtualColumn(alias = "name2")
	@JsonProperty("name2")
	private java.lang.Object name2;
	/**
	* name1
	*/
	@BussVirtualColumn(alias = "name1")
	@JsonProperty("name1")
	private java.lang.Object name1;

	public java.lang.Object getName3() {
		return this.name3;
	}

	public void setName3(java.lang.Object name3) {
		this.name3 = name3;
	}

	public java.lang.Object getName() {
		return this.name;
	}

	public void setName(java.lang.Object name) {
		this.name = name;
	}

	public java.lang.Object getName2() {
		return this.name2;
	}

	public void setName2(java.lang.Object name2) {
		this.name2 = name2;
	}

	public java.lang.Object getName1() {
		return this.name1;
	}

	public void setName1(java.lang.Object name1) {
		this.name1 = name1;
	}


}
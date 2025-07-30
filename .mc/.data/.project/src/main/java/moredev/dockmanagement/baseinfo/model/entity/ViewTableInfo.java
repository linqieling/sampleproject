package moredev.dockmanagement.baseinfo.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
 * 描述：车辆预约信息表字段模型
 * @author hqj
 * 2023-12-22
 */
@BussVirtualTable
@DataVersion
public class ViewTableInfo {

	/**
	* 字段值
	*/
	@BussVirtualColumn(alias = "COL_NO")
	@JsonProperty("colNo")
	private String colNo;
	/**
	* 字段名
	*/
	@BussVirtualColumn(alias = "COL_NAME")
	@JsonProperty("colName")
	private String colName;

	public String getColNo() {
		return this.colNo;
	}

	public void setColNo(String colNo) {
		this.colNo = colNo;
	}

	public String getColName() {
		return this.colName;
	}

	public void setColName(String colName) {
		this.colName = colName;
	}


}
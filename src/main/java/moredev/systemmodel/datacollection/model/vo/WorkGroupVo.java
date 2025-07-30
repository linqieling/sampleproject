package moredev.systemmodel.datacollection.model.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualColumn;
import com.more.fw.api.orm.annotation.BussVirtualTable;

@BussVirtualTable
public class WorkGroupVo {

	@BussVirtualColumn(alias = "PTIME")
	@JsonProperty("PTIME")
	private String ptime;

	@BussVirtualColumn(alias = "PVALUE")
	@JsonProperty("PVALUE")
	private String pvalue;

	@BussVirtualColumn(alias = "AREA_SN")
	@JsonProperty("AREA_SN")
	private String areaSn;

	@BussVirtualColumn(alias = "GROUP_CODE")
	@JsonProperty("GROUP_CODE")
	private String groupCode;

	public String getPtime() {
		return ptime;
	}

	public void setPtime(String ptime) {
		this.ptime = ptime;
	}

	public String getPvalue() {
		return pvalue;
	}

	public void setPvalue(String pvalue) {
		this.pvalue = pvalue;
	}

	public String getAreaSn() {
		return areaSn;
	}

	public void setAreaSn(String areaSn) {
		this.areaSn = areaSn;
	}

	public String getGroupCode() {
		return groupCode;
	}

	public void setGroupCode(String groupCode) {
		this.groupCode = groupCode;
	}


}

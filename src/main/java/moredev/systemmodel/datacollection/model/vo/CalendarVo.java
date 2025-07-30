package moredev.systemmodel.datacollection.model.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualColumn;
import com.more.fw.api.orm.annotation.BussVirtualTable;

@BussVirtualTable
public class CalendarVo {

	@BussVirtualColumn(alias = "M_WORK_DATE")
	@JsonProperty("mWorkDate")
	private String mWorkDate;

	@BussVirtualColumn(alias = "AREA_SN")
	@JsonProperty("areaSn")
	private String areaSn;

	public String getmWorkDate() {
		return mWorkDate;
	}

	public void setmWorkDate(String mWorkDate) {
		this.mWorkDate = mWorkDate;
	}

	public String getAreaSn() {
		return areaSn;
	}

	public void setAreaSn(String areaSn) {
		this.areaSn = areaSn;
	}

}

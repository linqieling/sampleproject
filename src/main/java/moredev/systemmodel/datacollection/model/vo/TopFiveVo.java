package moredev.systemmodel.datacollection.model.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualColumn;
import com.more.fw.api.orm.annotation.BussVirtualTable;

@BussVirtualTable
public class TopFiveVo {

	@BussVirtualColumn(alias = "ERROR_CODE")
	@JsonProperty("ERROR_CODE")
	private String errorCode;

	@BussVirtualColumn(alias = "ERROR_NAME")
	@JsonProperty("ERROR_NAME")
	private String errorName;

	@BussVirtualColumn(alias = "ERROR_NUM")
	@JsonProperty("ERROR_NUM")
	private String errorNum;

	@BussVirtualColumn(alias = "WORK_STATIONSN")
	@JsonProperty("WORK_STATIONSN")
	private String workStationsn;

	public String getErrorCode() {
		return errorCode;
	}

	public void setErrorCode(String errorCode) {
		this.errorCode = errorCode;
	}

	public String getErrorName() {
		return errorName;
	}

	public void setErrorName(String errorName) {
		this.errorName = errorName;
	}

	public String getErrorNum() {
		return errorNum;
	}

	public void setErrorNum(String errorNum) {
		this.errorNum = errorNum;
	}

	public String getWorkStationsn() {
		return workStationsn;
	}

	public void setWorkStationsn(String workStationsn) {
		this.workStationsn = workStationsn;
	}

}

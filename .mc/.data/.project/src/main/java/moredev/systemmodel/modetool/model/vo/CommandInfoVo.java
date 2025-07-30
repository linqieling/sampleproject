package moredev.systemmodel.modetool.model.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;

public class CommandInfoVo {

	@Column(name = "OFFSET")
	@JsonProperty("offset")
	private int offset;

	@Column(name = "LIMIT")
	@JsonProperty("limit")
	private int limit;

	@Column(name = "TCL_CODE")
	@JsonProperty("tclCode")
	private String tclCode;

	@Column(name = "TCL_NAME")
	@JsonProperty("tclName")
	private String tclName;

	public int getOffset() {
		return offset;
	}

	public void setOffset(int offset) {
		this.offset = offset;
	}

	public int getLimit() {
		return limit;
	}

	public void setLimit(int limit) {
		this.limit = limit;
	}

	public String getTclCode() {
		return tclCode;
	}

	public void setTclCode(String tclCode) {
		this.tclCode = tclCode;
	}

	public String getTclName() {
		return tclName;
	}

	public void setTclName(String tclName) {
		this.tclName = tclName;
	}

}

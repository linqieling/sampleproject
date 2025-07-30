package moredev.systemmodel.datacollection.model.vo;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualColumn;
import com.more.fw.api.orm.annotation.BussVirtualTable;

@BussVirtualTable
public class GroupQulityVo {

	@BussVirtualColumn(alias = "OK_PCS")
	@JsonProperty("OK_PCS")
	private BigDecimal okPcs;

	@BussVirtualColumn(alias = "NG_PCS")
	@JsonProperty("NG_PCS")
	private BigDecimal ngPcs;

	@BussVirtualColumn(alias = "GROUP_CODE")
	@JsonProperty("GROUP_CODE")
	private String groupCode;

	@BussVirtualColumn(alias = "AREA_SN")
	@JsonProperty("AREA_SN")
	private String areaSn;

	public BigDecimal getOkPcs() {
		return okPcs;
	}

	public void setOkPcs(BigDecimal okPcs) {
		this.okPcs = okPcs;
	}

	public BigDecimal getNgPcs() {
		return ngPcs;
	}

	public void setNgPcs(BigDecimal ngPcs) {
		this.ngPcs = ngPcs;
	}

	public String getGroupCode() {
		return groupCode;
	}

	public void setGroupCode(String groupCode) {
		this.groupCode = groupCode;
	}

	public String getAreaSn() {
		return areaSn;
	}

	public void setAreaSn(String areaSn) {
		this.areaSn = areaSn;
	}

}

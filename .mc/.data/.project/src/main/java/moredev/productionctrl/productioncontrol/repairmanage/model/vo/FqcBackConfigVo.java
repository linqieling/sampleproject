package moredev.productionctrl.productioncontrol.repairmanage.model.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualColumn;
import com.more.fw.api.orm.annotation.BussVirtualTable;

@BussVirtualTable
public class FqcBackConfigVo {
	@BussVirtualColumn(alias = "DOC_NO")
	@JsonProperty("docNo")
	private String docNo;

	@BussVirtualColumn(alias = "SCHEME_ID")
	@JsonProperty("schemeId")
	private String schemeId;

	@BussVirtualColumn(alias = "REPAIRE_REFLOW_GROUP")
	@JsonProperty("repaireReflowGroup")
	private String repaireReflowGroup;

	@BussVirtualColumn(alias = "GROUP_CODE")
	@JsonProperty("groupCode")
	private String groupCode;

	@BussVirtualColumn(alias = "GROUP_ID")
	@JsonProperty("groupId")
	private String groupId;

	public String getDocNo() {
		return docNo;
	}

	public void setDocNo(String docNo) {
		this.docNo = docNo;
	}

	public String getSchemeId() {
		return schemeId;
	}

	public void setSchemeId(String schemeId) {
		this.schemeId = schemeId;
	}

	public String getRepaireReflowGroup() {
		return repaireReflowGroup;
	}

	public void setRepaireReflowGroup(String repaireReflowGroup) {
		this.repaireReflowGroup = repaireReflowGroup;
	}

	public String getGroupCode() {
		return groupCode;
	}

	public void setGroupCode(String groupCode) {
		this.groupCode = groupCode;
	}

	public String getGroupId() {
		return groupId;
	}

	public void setGroupId(String groupId) {
		this.groupId = groupId;
	}

}

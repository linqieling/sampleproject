package com.more.mes.base.wms.pickscheme.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;

/**  
 * @ClassName: TestFileSchemeIdVo
 * @Description: 拣货策略备注
 * @author chs
 * @date 2022-09-23 02:36:18 
*/

public class PickSchemeMemoVo {
	
	@Column(name = "MEMO")
	@JsonProperty("memo")
	private String memo;
	
	@Column(name = "SCHEME_ID")
	@JsonProperty("schemeId")
	private String schemeId;
	


	public String getMemo() {
		return memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public String getSchemeId() {
		return schemeId;
	}

	public void setSchemeId(String schemeId) {
		this.schemeId = schemeId;
	}
	



}

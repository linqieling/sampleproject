package moredev.productionctrl.technologymanagement.processflow.model.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;

import moredev.productionctrl.technologymanagement.processflow.model.entity.CoTechnicsRouteParam;

/**
 * @Title 工艺流程管控参数VO
 * @description 工艺流程管控参数VO
 * @ClassName CoTechnicsRouteParamVo.java
 * @author mkc
 * @version 1.0 developer 2023年5月16日 下午7:51:52 created
 * @see CoTechnicsRouteParamVo.java
 * @since 2023年5月16日 下午7:51:52
 * @Copyright: Copyright (c) 2023
 * @Company: morelean
 */
public class CoTechnicsRouteParamVo extends CoTechnicsRouteParam{
	/**
	* 流程控制连线ID
	*/
	@Column(name = "LINK_ID")
	@JsonProperty("linkId")
	private String linkId;
	
	/**
	* 条件符号
	*/
	@Column(name = "CONN_SYMBOL_DEF")
	@JsonProperty("connSymbolDef")
	private String connSymbolDef;

	public String getLinkId() {
		return linkId;
	}

	public void setLinkId(String linkId) {
		this.linkId = linkId;
	}

	public String getConnSymbolDef() {
		return connSymbolDef;
	}

	public void setConnSymbolDef(String connSymbolDef) {
		this.connSymbolDef = connSymbolDef;
	}

}

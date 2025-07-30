package moredev.productionctrl.technologymanagement.processflow.model.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;

import moredev.productionctrl.technologymanagement.processflow.model.entity.CoTechnicsRouteGroup;

/**
 * @Title 工艺工序VO
 * @description 工艺工序VO
 * @ClassName CoTechnicsRouteGroupVo.java
 * @author mkc
 * @version 1.0 developer 2023年5月18日 下午4:04:22 created
 * @see CoTechnicsRouteGroupVo.java
 * @since 2023年5月18日 下午4:04:22
 * @Copyright: Copyright (c) 2023
 * @Company: morelean
 */
public class CoTechnicsRouteGroupVo extends CoTechnicsRouteGroup {
	/**
	* 工序类型（数据字典  CRC_GROUP_TYPE）
	*/
	@Column(name = "PROCESS_TYPE")
	@JsonProperty("processType")
	private String processType;

	public String getProcessType() {
		return processType;
	}

	public void setProcessType(String processType) {
		this.processType = processType;
	}
}

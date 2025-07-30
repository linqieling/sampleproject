package moredev.configinfo.processconfiguration.operationinformation.model.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;

import moredev.configinfo.processconfiguration.operationinformation.model.entity.CoGroup;

/**
 * @Description:TODO
 * @version 1.0
 * @author hqj
 * @date 2023年1月9日 下午3:37:42
 */
public class CoGroupVo extends CoGroup {
	@Column(name = "PRODUCT_STEP_NAME")
	@JsonProperty("productStepName")
	private String productStepName;

	@Column(name = "GROUP_TYPE_NAME")
	@JsonProperty("groupTypeName")
	private String groupTypeName;

	public String getProductStepName() {
		return productStepName;
	}

	public void setProductStepName(String productStepName) {
		this.productStepName = productStepName;
	}

	public String getGroupTypeName() {
		return groupTypeName;
	}

	public void setGroupTypeName(String groupTypeName) {
		this.groupTypeName = groupTypeName;
	}

}


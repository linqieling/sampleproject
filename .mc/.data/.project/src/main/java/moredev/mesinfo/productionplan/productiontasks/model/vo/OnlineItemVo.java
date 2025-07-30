package moredev.mesinfo.productionplan.productiontasks.model.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;

/**
 * @Description:管控物料业务对象
 * @version 1.0
 * @author hqj
 * @date 2023年2月9日 下午1:59:38
 */
public class OnlineItemVo {

	@Column(name = "MODEL_CODE")
	@JsonProperty("modelCode")
	private String modelCode;

	@Column(name = "ITEM_NAME")
	@JsonProperty("itemName")
	private String itemName;

	@Column(name = "ITEM_TYPE")
	@JsonProperty("itemType")
	private String itemType;

	@Column(name = "GROUP_NAME")
	@JsonProperty("groupName")
	private String groupName;

	@Column(name = "CONTROL_QTY")
	@JsonProperty("controlQty")
	private String controlQty;

	@Column(name = "ITEM_SOURCE")
	@JsonProperty("itemSource")
	private String itemSource;

	@Column(name = "CREATE_USER_NAME")
	@JsonProperty("creatUserName")
	private String creatUserName;

	@Column(name = "CREATE_TIME")
	@JsonProperty("createTime")
	private String createTime;

	@Column(name = "ITEM_SPEC")
	@JsonProperty("itemSpec")
	private String itemSpec;

	public String getItemSpec() {
		return itemSpec;
	}  

	public void setItemSpec(String itemSpec) {
		this.itemSpec = itemSpec;
	}

	public String getModelCode() {
		return modelCode;
	}

	public void setModelCode(String modelCode) {
		this.modelCode = modelCode;
	}

	public String getItemName() {
		return itemName;
	}

	public void setItemName(String itemName) {
		this.itemName = itemName;
	}

	public String getGroupName() {
		return groupName;
	}

	public void setGroupName(String groupName) {
		this.groupName = groupName;
	}

	public String getControlQty() {
		return controlQty;
	}

	public void setControlQty(String controlQty) {
		this.controlQty = controlQty;
	}

	public String getCreatUserName() {
		return creatUserName;
	}

	public void setCreatUserName(String creatUserName) {
		this.creatUserName = creatUserName;
	}

	public String getCreateTime() {
		return createTime;
	}

	public void setCreateTime(String createTime) {
		this.createTime = createTime;
	}

	public String getItemType() {
		return itemType;
	}

	public void setItemType(String itemType) {
		this.itemType = itemType;
	}

	public String getItemSource() {
		return itemSource;
	}

	public void setItemSource(String itemSource) {
		this.itemSource = itemSource;
	}

}


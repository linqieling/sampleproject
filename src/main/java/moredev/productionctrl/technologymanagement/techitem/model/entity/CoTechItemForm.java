package moredev.productionctrl.technologymanagement.techitem.model.entity;

public class CoTechItemForm {
	/**
	* 组立顺序
	*/
	private String assySeq;
	
	/**
	* 管控数量
	*/
	private String controlQty;
	/**
	* 物料ID
	*/
	private String itemCodeId;

	private String tipsMsg;

	/**
	* 可选物料(Y/N)
	*/
	private String isOptional;
	/**
	*生产工序ID
	*/
	private String groupId;
	@Override
	public String toString() {
		return "CoTechItemForm [assySeq=" + assySeq + ", controlQty=" + controlQty + ", itemCodeId=" + itemCodeId
				+ ", tipsMsg=" + tipsMsg + ", isOptional=" + isOptional + ", groupId=" + groupId + ", itemCode="
				+ itemCode + ", itemName=" + itemName + "]";
	}
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((assySeq == null) ? 0 : assySeq.hashCode());
		result = prime * result + ((controlQty == null) ? 0 : controlQty.hashCode());
		result = prime * result + ((groupId == null) ? 0 : groupId.hashCode());
		result = prime * result + ((isOptional == null) ? 0 : isOptional.hashCode());
		result = prime * result + ((itemCode == null) ? 0 : itemCode.hashCode());
		result = prime * result + ((itemCodeId == null) ? 0 : itemCodeId.hashCode());
		result = prime * result + ((itemName == null) ? 0 : itemName.hashCode());
		result = prime * result + ((tipsMsg == null) ? 0 : tipsMsg.hashCode());
		return result;
	}
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		CoTechItemForm other = (CoTechItemForm) obj;
		if (assySeq == null) {
			if (other.assySeq != null)
				return false;
		} else if (!assySeq.equals(other.assySeq))
			return false;
		if (controlQty == null) {
			if (other.controlQty != null)
				return false;
		} else if (!controlQty.equals(other.controlQty))
			return false;
		if (groupId == null) {
			if (other.groupId != null)
				return false;
		} else if (!groupId.equals(other.groupId))
			return false;
		if (isOptional == null) {
			if (other.isOptional != null)
				return false;
		} else if (!isOptional.equals(other.isOptional))
			return false;
		if (itemCode == null) {
			if (other.itemCode != null)
				return false;
		} else if (!itemCode.equals(other.itemCode))
			return false;
		if (itemCodeId == null) {
			if (other.itemCodeId != null)
				return false;
		} else if (!itemCodeId.equals(other.itemCodeId))
			return false;
		if (itemName == null) {
			if (other.itemName != null)
				return false;
		} else if (!itemName.equals(other.itemName))
			return false;
		if (tipsMsg == null) {
			if (other.tipsMsg != null)
				return false;
		} else if (!tipsMsg.equals(other.tipsMsg))
			return false;
		return true;
	}
	public String getAssySeq() {
		return assySeq;
	}
	public void setAssySeq(String assySeq) {
		this.assySeq = assySeq;
	}
	public String getControlQty() {
		return controlQty;
	}
	public void setControlQty(String controlQty) {
		this.controlQty = controlQty;
	}
	public String getItemCodeId() {
		return itemCodeId;
	}
	public void setItemCodeId(String itemCodeId) {
		this.itemCodeId = itemCodeId;
	}
	public String getTipsMsg() {
		return tipsMsg;
	}
	public void setTipsMsg(String tipsMsg) {
		this.tipsMsg = tipsMsg;
	}
	public String getIsOptional() {
		return isOptional;
	}
	public void setIsOptional(String isOptional) {
		this.isOptional = isOptional;
	}
	public String getGroupId() {
		return groupId;
	}
	public void setGroupId(String groupId) {
		this.groupId = groupId;
	}
	public String getItemCode() {
		return itemCode;
	}
	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}
	public String getItemName() {
		return itemName;
	}
	public void setItemName(String itemName) {
		this.itemName = itemName;
	}
	public String getUseQty() {
		return useQty;
	}
	public void setUseQty(String useQty) {
		this.useQty = useQty;
	}
	public String getProductSide() {
		return productSide;
	}
	public void setProductSide(String productSide) {
		this.productSide = productSide;
	}

	/**
	物料料号
	*/
	private String itemCode;
	/**
	物料名称
	*/
	private String itemName;
	/**
	 * 使用次数
	 */
	private String useQty; 
	/**
	 * 面别
	 */
	private String productSide;

	

}

package moredev.makecenter.model.entity.vo;

import java.math.BigDecimal;

public class ComponentInfoVo{
	
	private String keypSn;
	
	private String itemCode;
	
	private String itemName;
	
	private BigDecimal keypQty;
	
	private String status;
	
	private String groupCode;
	
	private String itemSource;
	
	private String isValid;

	public String getKeypSn() {
		return keypSn;
	}

	public void setKeypSn(String keypSn) {
		this.keypSn = keypSn;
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

	public BigDecimal getKeypQty() {
		return keypQty;
	}

	public void setKeypQty(BigDecimal keypQty) {
		this.keypQty = keypQty;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getGroupCode() {
		return groupCode;
	}

	public void setGroupCode(String groupCode) {
		this.groupCode = groupCode;
	}

	public String getItemSource() {
		return itemSource;
	}

	public void setItemSource(String itemSource) {
		this.itemSource = itemSource;
	}

	public String getIsValid() {
		return isValid;
	}

	public void setIsValid(String isValid) {
		this.isValid = isValid;
	}
	
	
	
}


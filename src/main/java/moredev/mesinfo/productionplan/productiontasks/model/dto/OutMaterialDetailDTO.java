package moredev.mesinfo.productionplan.productiontasks.model.dto;

import java.math.BigDecimal;

/**
 * @Description:TODO
 * @version 1.0
 * @author cqf
 * @date 2024年9月9日 下午10:55:10
 */
public class OutMaterialDetailDTO {
	
	/**
	 * 物料料号
	 */
	private String itemCode;
	
	/**
	 * 物料料号ID
	 */
	private String itemCodeId;

	/**
	 * 物料名称
	 */
	private String itemName;
	
	/**
	 * 物料规格
	 */
	private String itemSpec;
	
	/**
	 * 项次
	 */
	private BigDecimal itemSeq;
	
	/**
	 * 单位用量
	 */
	private BigDecimal singleQty;
	
	/**
	 * 计划数量
	 */
	private BigDecimal planQty;
	/**
	 * 属性管控类型
	 */
	private String controlType;
	/**
	 * 属性管控值
	 */
	private String controlValue;
	
	/**
	 * 仓库
	 */
	private String whId;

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

	public String getItemSpec() {
		return itemSpec;
	}

	public void setItemSpec(String itemSpec) {
		this.itemSpec = itemSpec;
	}

	public BigDecimal getSingleQty() {
		return singleQty;
	}

	public void setSingleQty(BigDecimal singleQty) {
		this.singleQty = singleQty;
	}

	public BigDecimal getPlanQty() {
		return planQty;
	}

	public void setPlanQty(BigDecimal planQty) {
		this.planQty = planQty;
	}

	public String getControlType() {
		return controlType;
	}

	public void setControlType(String controlType) {
		this.controlType = controlType;
	}

	public String getControlValue() {
		return controlValue;
	}

	public void setControlValue(String controlValue) {
		this.controlValue = controlValue;
	}

	public String getWhId() {
		return whId;
	}

	public void setWhId(String whId) {
		this.whId = whId;
	}

	public String getItemCodeId() {
		return itemCodeId;
	}

	public void setItemCodeId(String itemCodeId) {
		this.itemCodeId = itemCodeId;
	}

	public BigDecimal getItemSeq() {
		return itemSeq;
	}

	public void setItemSeq(BigDecimal itemSeq) {
		this.itemSeq = itemSeq;
	}
	
}


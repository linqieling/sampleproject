package moredev.mesinfo.productionplan.productiontasks.model.vo;

import java.math.BigDecimal;

import moredev.mesinfo.productionplan.productiontasks.model.entity.PmMoBase;

/**
 * 
 * @ClassName: PmMoBaseVo
 * @Description: 制令单视图
 * @author wangxiang
 * @date 2023-02-27 14:04:32
 */
public class PmMoBaseVo extends PmMoBase {

	/**
	 * 物料料号
	 */
	private String itemCode;
	/**
	 * 物料名称
	 */
	private String itemName;
	/**
	 * 物料规格
	 */
	private String itemSpec;
	
	/**
	 * 产品版本
	 */
	private String modelVer;
	
	/**
	 * 上线计划数量
	 */
	private BigDecimal onLinePlanQty;
	
	
	
	public String getModelVer() {
		return modelVer;
	}
	public void setModelVer(String modelVer) {
		this.modelVer = modelVer;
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
	public String getItemSpec() {
		return itemSpec;
	}
	public void setItemSpec(String itemSpec) {
		this.itemSpec = itemSpec;
	}
	public BigDecimal getOnLinePlanQty() {
		return onLinePlanQty;
	}
	public void setOnLinePlanQty(BigDecimal onLinePlanQty) {
		this.onLinePlanQty = onLinePlanQty;
	}

 
	
}

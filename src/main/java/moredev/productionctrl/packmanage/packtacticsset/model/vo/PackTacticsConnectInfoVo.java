package moredev.productionctrl.packmanage.packtacticsset.model.vo;

import moredev.productionctrl.packmanage.packtacticsset.model.entity.PackTacticsConnectInfo;

/**
 * 
 * @ClassName: PackTacticsConnectInfoVo
 * @Description: 关联关系拓展类
 * @author wangxiang
 * @date 2023-02-20 17:16:26
 */
public class PackTacticsConnectInfoVo  extends PackTacticsConnectInfo{
	
	

	/**
	 * 包装策略设置编码
	 */
	private String tacticsCode ;
	/**
	 * 包装策略设置名称
	 */
	private String tacticsName ;
	
	/**
	 * 客户编码
	 */
	private String custCode ;
	/**
	 * 客户名称
	 */
	private String custName ;
	
	/**
	 * 客户简称 
	 */
	private String  custAbbreviation;
	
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
	 * 版本
	 */
	private String modelVer;
	
	/**
	 * 工单号
	 */
	private String projectNo;
	
	
	
	public String getProjectNo() {
		return projectNo;
	}
	public void setProjectNo(String projectNo) {
		this.projectNo = projectNo;
	}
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
	public String getCustAbbreviation() {
		return custAbbreviation;
	}
	public void setCustAbbreviation(String custAbbreviation) {
		this.custAbbreviation = custAbbreviation;
	}
	public String getTacticsCode() {
		return tacticsCode;
	}
	public void setTacticsCode(String tacticsCode) {
		this.tacticsCode = tacticsCode;
	}
	public String getTacticsName() {
		return tacticsName;
	}
	public void setTacticsName(String tacticsName) {
		this.tacticsName = tacticsName;
	}
	public String getCustCode() {
		return custCode;
	}
	public void setCustCode(String custCode) {
		this.custCode = custCode;
	}
	public String getCustName() {
		return custName;
	}
	public void setCustName(String custName) {
		this.custName = custName;
	}
	
	
	
}

package moredev.productionctrl.technologymanagement.techitem.model.entity;

public class CotechItemVo  {
	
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
	/**
	*可控提示
	*/

	private String tipsMsg;

	/**
	* 可选物料(Y/N)
	*/
	private String isOptional;
	/**
	*生产工序ID
	*/
	private String groupId;
	/**
	*物料名称
	*/
	private String itemName;
	/**
	*物料料号
	*/
	private String itemCode;

	//--------------

	/**
	 *面别 
	 */
	private String productSide;
	/**
	 *工序
	 */
	private String groupName;
	/**
	 *阶别
	 */
	private String productStep;
	/**
	 *产品料号
	 */
	private String modelCode;
	/**
	 *产品版本
	 */ 
	private String modelVer;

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
	public String getItemName() {
		return itemName;
	}
	public void setItemName(String itemName) {
		this.itemName = itemName;
	}
	public String getItemCode() {
		return itemCode;
	}
	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public String getProductSide() {
		return productSide;
	}

	public void setProductSide(String productSide) {
		this.productSide = productSide;
	}

	public String getGroupName() {
		return groupName;
	}

	public void setGroupName(String groupName) {
		this.groupName = groupName;
	}

	public String getProductStep() {
		return productStep;
	}

	public void setProductStep(String productStep) {
		this.productStep = productStep;
	}

	public String getModelCode() {
		return modelCode;
	}

	public void setModelCode(String modelCode) {
		this.modelCode = modelCode;
	}

	public String getModelVer() {
		return modelVer;
	}

	public void setModelVer(String modelVer) {
		this.modelVer = modelVer;
	}
}
	
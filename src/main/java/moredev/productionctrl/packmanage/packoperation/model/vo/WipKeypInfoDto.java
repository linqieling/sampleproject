package moredev.productionctrl.packmanage.packoperation.model.vo;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
public class WipKeypInfoDto implements Serializable{

	private static final long serialVersionUID = 1L;

	/**
	 * 创建时间
	 */
	private Date createTime;
	/**
	 * 创建人
	 */
	private String createUser;
	/**
	 * 组织机构
	 */
	private String dataAuth;
	/**
	 * 部门
	 */
	private String deptId;
	/**
	 * 修改时间
	 */
	private Date editTime;
	/**
	 * 修改人
	 */
	private String editUser;
	/**
	 * 主键
	 */
	private String id;
	/**
	 * 线别
	 */
	private String areaSn;
	/**
	 * 组装顺序
	 */
	private BigDecimal assySeq;
	/**
	 * 组装工序
	 */
	private String groupCode;
	/**
	 * 工序名称
	 */
	private String groupName;
	/**
	 * 组装工序顺序
	 */
	private BigDecimal groupSeq;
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
	 * 物料来源（数据字典：ITEM_SOURCE）
	 */
	private String itemSource;
	/**
	 * 物料类型（数据字典：TCEI_ITEM_TYPE）
	 */
	private String itemType;
	/**
	 * 物料类型名称
	 */
	private String itemTypeName;
	/**
	 * 零件号
	 */
	private String customerPn;
	/**
	 * 组件数量
	 */
	private BigDecimal keypQty;
	/**
	 * 组件SN
	 */
	private String keypSn;
	/**
	 * 组装时间
	 */
	private Date keypTime;
	/**
	 * 管控类型 0表示工单 1表示批次 2表示单个
	 */
	private String keypType;
	/**
	 * 备注
	 */
	private String memo;
	/**
	 * 产品料号
	 */
	private String modelCode;
	/**
	 * 产品名称
	 */
	private String modelName;
	/**
	 * 制令单号
	 */
	private String moNumber;
	/**
	 * 操作时间
	 */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date operationTime;
	/**
	 * 操作人员
	 */
	private String operationUser;
	/**
	 * 生产阶别
	 */
	private String productStep;
	/**
	 * 产品SN
	 */
	private String proSn;
	/**
	 * 替换后组件ID
	 */
	private String replaceId;
	/**
	 * 工序ID
	 */
	private String routeGroupId;
	/**
	 * 状态（数据字典：KEYP_STATUS）
	 */
	private String status;
	/**
	 * 是否有效
	 */
	private String validFlag;
	/**
	 * 工作中心ID
	 */
	private String workstationId;
	/**
	 * 工作中心SN
	 */
	private String workstationSn;
	/**
	 * 供应商
	 */
	private String supplierCode;
	/**
	 * 供应商
	 */
	private String supplierName;
	/**
	 * 发货日期
	 */
	private String shipmentDate;

	/**
	 * 组件组装管控提示信息
	 */
	private String tipsMsg;

	/**
	 * 组件发货日期或产品SN
	 */
	private String shipmentDateOrSn;

	public Date getCreateTime() {
		return createTime;
	}

	public String getCreateUser() {
		return createUser;
	}

	public String getDataAuth() {
		return dataAuth;
	}

	public String getDeptId() {
		return deptId;
	}

	public Date getEditTime() {
		return editTime;
	}

	public String getEditUser() {
		return editUser;
	}

	public String getId() {
		return id;
	}

	public String getAreaSn() {
		return areaSn;
	}

	public BigDecimal getAssySeq() {
		return assySeq;
	}

	public String getGroupCode() {
		return groupCode;
	}

	public BigDecimal getGroupSeq() {
		return groupSeq;
	}

	public String getItemCode() {
		return itemCode;
	}

	public String getItemSource() {
		return itemSource;
	}

	public String getItemType() {
		return itemType;
	}

	public BigDecimal getKeypQty() {
		return keypQty;
	}

	public String getKeypSn() {
		return keypSn;
	}

	public Date getKeypTime() {
		return keypTime;
	}

	public String getKeypType() {
		return keypType;
	}

	public String getMemo() {
		return memo;
	}

	public String getModelCode() {
		return modelCode;
	}

	public String getMoNumber() {
		return moNumber;
	}

	public String getOperationUser() {
		return operationUser;
	}

	public String getProductStep() {
		return productStep;
	}

	public String getProSn() {
		return proSn;
	}

	public String getReplaceId() {
		return replaceId;
	}

	public String getRouteGroupId() {
		return routeGroupId;
	}

	public String getStatus() {
		return status;
	}

	public String getValidFlag() {
		return validFlag;
	}

	public String getWorkstationId() {
		return workstationId;
	}

	public String getWorkstationSn() {
		return workstationSn;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	public void setCreateUser(String createUser) {
		this.createUser = createUser;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public void setDeptId(String deptId) {
		this.deptId = deptId;
	}

	public void setEditTime(Date editTime) {
		this.editTime = editTime;
	}

	public void setEditUser(String editUser) {
		this.editUser = editUser;
	}

	public void setId(String id) {
		this.id = id;
	}

	public void setAreaSn(String areaSn) {
		this.areaSn = areaSn;
	}

	public void setAssySeq(BigDecimal assySeq) {
		this.assySeq = assySeq;
	}

	public void setGroupCode(String groupCode) {
		this.groupCode = groupCode;
	}

	public void setGroupSeq(BigDecimal groupSeq) {
		this.groupSeq = groupSeq;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public void setItemSource(String itemSource) {
		this.itemSource = itemSource;
	}

	public void setItemType(String itemType) {
		this.itemType = itemType;
	}

	public void setKeypQty(BigDecimal keypQty) {
		this.keypQty = keypQty;
	}

	public void setKeypSn(String keypSn) {
		this.keypSn = keypSn;
	}

	public void setKeypTime(Date keypTime) {
		this.keypTime = keypTime;
	}

	public void setKeypType(String keypType) {
		this.keypType = keypType;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public void setModelCode(String modelCode) {
		this.modelCode = modelCode;
	}

	public void setMoNumber(String moNumber) {
		this.moNumber = moNumber;
	}

	public void setOperationUser(String operationUser) {
		this.operationUser = operationUser;
	}

	public void setProductStep(String productStep) {
		this.productStep = productStep;
	}

	public void setProSn(String proSn) {
		this.proSn = proSn;
	}

	public void setReplaceId(String replaceId) {
		this.replaceId = replaceId;
	}

	public void setRouteGroupId(String routeGroupId) {
		this.routeGroupId = routeGroupId;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public void setValidFlag(String validFlag) {
		this.validFlag = validFlag;
	}

	public void setWorkstationId(String workstationId) {
		this.workstationId = workstationId;
	}

	public void setWorkstationSn(String workstationSn) {
		this.workstationSn = workstationSn;
	}

	public String getSupplierCode() {
		return supplierCode;
	}

	public String getShipmentDate() {
		return shipmentDate;
	}

	public void setSupplierCode(String supplierCode) {
		this.supplierCode = supplierCode;
	}

	public void setShipmentDate(String shipmentDate) {
		this.shipmentDate = shipmentDate;
	}

	public Date getOperationTime() {
		return operationTime;
	}

	public void setOperationTime(Date operationTime) {
		this.operationTime = operationTime;
	}

	public String getGroupName() {
		return groupName;
	}

	public void setGroupName(String groupName) {
		this.groupName = groupName;
	}

	public String getCustomerPn() {
		return customerPn;
	}

	public void setCustomerPn(String customerPn) {
		this.customerPn = customerPn;
	}

	public String getModelName() {
		return modelName;
	}

	public void setModelName(String modelName) {
		this.modelName = modelName;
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

	public String getItemTypeName() {
		return itemTypeName;
	}

	public void setItemTypeName(String itemTypeName) {
		this.itemTypeName = itemTypeName;
	}

	public String getSupplierName() {
		return supplierName;
	}

	public void setSupplierName(String supplierName) {
		this.supplierName = supplierName;
	}

	public String getTipsMsg() {
		return tipsMsg;
	}

	public void setTipsMsg(String tipsMsg) {
		this.tipsMsg = tipsMsg;
	}

	public String getShipmentDateOrSn() {
		return shipmentDateOrSn;
	}

	public void setShipmentDateOrSn(String shipmentDateOrSn) {
		this.shipmentDateOrSn = shipmentDateOrSn;
	}

}

package moredev.productionctrl.productioncontrol.repairmanage.model.vo;

import java.math.BigDecimal;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;

import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipKeypScarpRecord;
import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipRepair;

public class RepairHttpVo {

	@Column(name = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;

	@Column(name = "WORKSTATION_ID")
	@JsonProperty("workStationId")
	private String workStationId;

	@Column(name = "WORKSTATION_SN")
	@JsonProperty("workStationSn")
	private String workStationSn;

	@Column(name = "PRO_SN")
	@JsonProperty("proSn")
	private String proSn;

	@Column(name = "TYPE")
	@JsonProperty("type")
	private String type;

	@Column(name = "MO_NUMBER")
	@JsonProperty("moNumber")
	private String moNumber;

	@Column(name = "ERROR_CODE")
	@JsonProperty("errorCode")
	private String errorCode;

	@Column(name = "EC_POINT")
	@JsonProperty("ecPoint")
	private String ecPoint;

	@Column(name = "EC_POINTQTY")
	@JsonProperty("ecPointQty")
	private BigDecimal ecPointQty;

	@Column(name = "ERROR_QTY")
	@JsonProperty("errorQty")
	private BigDecimal errorQty;

	@Column(name = "MODEL_CODE_ID")
	@JsonProperty("modelCodeId")
	private String modelCodeId;

	@Column(name = "ERROR_PHOTO")
	@JsonProperty("errorPhoto")
	private String[] errorPhoto;
	
	
	@Column(name = "SCARP_RECORDS")
	@JsonProperty("scarpRecords")
	private List<WipKeypScarpRecord> scarpRecords;
	
	/**
	* 报废原因
	*/
	@Column(name = "SCARP_REASON")
	@JsonProperty("scarpReason")
	private String scarpReason;
	
	@Column(name = "REPAIR")
	@JsonProperty("repair")
	private WipRepair repair;
	
	
	/**
	* 报废类型（0人为损坏，1物料不良，2工艺报废，3设备故障，4其他)
	*/
	@Column(name = "SCARP_TYPE")
	@JsonProperty("scarpType")
	private String scarpType;
	
	/**
	* 报废数量
	*/
	@Column(name = "SCARP_NUM")
	@JsonProperty("scarpNum")
	private BigDecimal scarpNum;
	
	
	/**
	* 不良点位
	*/
	@Column(name = "ERROR_POINT")
	@JsonProperty("errorPoint")
	private String errorPoint;
	
	
	/**
	* 物料SN
	*/
	@Column(name = "ITEM_SN")
	@JsonProperty("itemSn")
	private String itemSn;
	
	/**
	* 生产阶别
	*/
	@Column(name = "PRODUCT_STEP")
	@JsonProperty("productStep")
	private String productStep;
	
	/**
	* 替换组件SN
	*/
	@Column(name = "KEYP_SN_NEW")
	@JsonProperty("keypSnNew")
	private String keypSnNew;
	
	/**
	* 原组件SN
	*/
	@Column(name = "KEYP_SN_OLD")
	@JsonProperty("keypSnOld")
	private String keypSnOld;
	
	/**
	* 物料来源
	*/
	@Column(name = "ITEM_SOURCE")
	@JsonProperty("itemSource")
	private String itemSource;
	
	/**
	* 不良处理
	*/
	@Column(name = "KEYP_SN_HANDLE")
	@JsonProperty("keypSnHandle")
	private String keypSnHandle;
	
	/**
	* 替换原因
	*/
	@Column(name = "REPLACE_REASON")
	@JsonProperty("replaceReason")
	private String replaceReason;
	
	/**
	* 不良原因
	*/
	@Column(name = "ERROR_REASON")
	@JsonProperty("errorReason")
	private String errorReason;
	
	
	/**
	* 维修工作中心
	*/
	@Column(name = "REPLACE_WORKSTAION_ID")
	@JsonProperty("replaceWorkstaionId")
	private String replaceWorkstaionId;
	
	/**
	* 维修工作中心SN
	*/
	@Column(name = "REPLACE_WORKSTAION_SN")
	@JsonProperty("replaceWorkstaionSn")
	private String replaceWorkstaionSn;
	
	/**
	 * 下一工序ID
	 */
	@Column(name = "SOURCE_GROUP_ID")
	@JsonProperty("sourceGroupId")
	private String sourceGroupId;

	/**
	 * 下一工序ID
	 */
	@Column(name = "NEXT_GROUP")
	@JsonProperty("nextGroup")
	private String nextGroup;

	/**
	 * 产品维修ID
	 */
	@Column(name = "DATA_ID")
	@JsonProperty("dataId")
	private String dataId;

	/**
	 * 工序编码
	 */
	@Column(name = "GROUP_CODE")
	@JsonProperty("groupCode")
	private String groupCode;
	

	/**
	 * 组件SN
	 */
	@Column(name = "KEYP_SN")
	@JsonProperty("keypSn")
	private String keypSn;
	
	public String getKeypSn() {
		return keypSn;
	}

	public void setKeypSn(String keypSn) {
		this.keypSn = keypSn;
	}
	

	public String getWorkStationId() {
		return workStationId;
	}

	public void setWorkStationId(String workStationId) {
		this.workStationId = workStationId;
	}

	public String getProSn() {
		return proSn;
	}

	public void setProSn(String proSn) {
		this.proSn = proSn;
	}

	public String getDataAuth() {
		return dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public String getWorkStationSn() {
		return workStationSn;
	}

	public void setWorkStationSn(String workStationSn) {
		this.workStationSn = workStationSn;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public String getMoNumber() {
		return moNumber;
	}

	public void setMoNumber(String moNumber) {
		this.moNumber = moNumber;
	}

	public String getErrorCode() {
		return errorCode;
	}

	public void setErrorCode(String errorCode) {
		this.errorCode = errorCode;
	}

	public String getEcPoint() {
		return ecPoint;
	}

	public void setEcPoint(String ecPoint) {
		this.ecPoint = ecPoint;
	}

	public BigDecimal getEcPointQty() {
		return ecPointQty;
	}

	public void setEcPointQty(BigDecimal ecPointQty) {
		this.ecPointQty = ecPointQty;
	}

	public BigDecimal getErrorQty() {
		return errorQty;
	}

	public void setErrorQty(BigDecimal errorQty) {
		this.errorQty = errorQty;
	}

	public String[] getErrorPhoto() {
		return errorPhoto;
	}

	public void setErrorPhoto(String[] errorPhoto) {
		this.errorPhoto = errorPhoto;
	}

	public String getModelCodeId() {
		return modelCodeId;
	}

	public void setModelCodeId(String modelCodeId) {
		this.modelCodeId = modelCodeId;
	}

	public List<WipKeypScarpRecord> getScarpRecords() {
		return scarpRecords;
	}

	public void setScarpRecords(List<WipKeypScarpRecord> scarpRecords) {
		this.scarpRecords = scarpRecords;
	}

	public String getScarpReason() {
		return scarpReason;
	}

	public void setScarpReason(String scarpReason) {
		this.scarpReason = scarpReason;
	}

	public String getScarpType() {
		return scarpType;
	}

	public void setScarpType(String scarpType) {
		this.scarpType = scarpType;
	}

	public BigDecimal getScarpNum() {
		return scarpNum;
	}

	public void setScarpNum(BigDecimal scarpNum) {
		this.scarpNum = scarpNum;
	}

	public String getErrorPoint() {
		return errorPoint;
	}

	public void setErrorPoint(String errorPoint) {
		this.errorPoint = errorPoint;
	}

	public String getItemSn() {
		return itemSn;
	}

	public void setItemSn(String itemSn) {
		this.itemSn = itemSn;
	}

	public String getProductStep() {
		return productStep;
	}

	public void setProductStep(String productStep) {
		this.productStep = productStep;
	}

	public WipRepair getRepair() {
		return repair;
	}

	public void setRepair(WipRepair repair) {
		this.repair = repair;
	}

	public String getKeypSnNew() {
		return keypSnNew;
	}

	public void setKeypSnNew(String keypSnNew) {
		this.keypSnNew = keypSnNew;
	}

	public String getKeypSnOld() {
		return keypSnOld;
	}

	public void setKeypSnOld(String keypSnOld) {
		this.keypSnOld = keypSnOld;
	}

	public String getItemSource() {
		return itemSource;
	}

	public void setItemSource(String itemSource) {
		this.itemSource = itemSource;
	}

	public String getKeypSnHandle() {
		return keypSnHandle;
	}

	public void setKeypSnHandle(String keypSnHandle) {
		this.keypSnHandle = keypSnHandle;
	}

	public String getReplaceReason() {
		return replaceReason;
	}

	public void setReplaceReason(String replaceReason) {
		this.replaceReason = replaceReason;
	}

	public String getErrorReason() {
		return errorReason;
	}

	public void setErrorReason(String errorReason) {
		this.errorReason = errorReason;
	}

	public String getReplaceWorkstaionId() {
		return replaceWorkstaionId;
	}

	public void setReplaceWorkstaionId(String replaceWorkstaionId) {
		this.replaceWorkstaionId = replaceWorkstaionId;
	}

	public String getReplaceWorkstaionSn() {
		return replaceWorkstaionSn;
	}

	public void setReplaceWorkstaionSn(String replaceWorkstaionSn) {
		this.replaceWorkstaionSn = replaceWorkstaionSn;
	}

	public String getSourceGroupId() {
		return sourceGroupId;
	}

	public void setSourceGroupId(String sourceGroupId) {
		this.sourceGroupId = sourceGroupId;
	}

	public String getNextGroup() {
		return nextGroup;
	}

	public void setNextGroup(String nextGroup) {
		this.nextGroup = nextGroup;
	}

	public String getDataId() {
		return dataId;
	}

	public void setDataId(String dataId) {
		this.dataId = dataId;
	}

	public String getGroupCode() {
		return groupCode;
	}

	public void setGroupCode(String groupCode) {
		this.groupCode = groupCode;
	}
	
	
}

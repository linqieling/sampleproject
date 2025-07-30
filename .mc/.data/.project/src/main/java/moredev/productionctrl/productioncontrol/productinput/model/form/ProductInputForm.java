package moredev.productionctrl.productioncontrol.productinput.model.form;

/**
 * 
 * @ClassName: ProductInputForm
 * @Description: 产品投入表单数据
 * @author wangxiang
 * @date 2023-04-03 15:34:38
 */
public class ProductInputForm {
	
	/**
	 * 扫描的SN
	 */
	private String scanSn;

	/**
	 * 产品SN
	 */
	private String proSn;
	
	/**
	 * 产品ID
	 */
	private String modelCodeId;
	/**
	 * 工作中心ID
	 */
	private String workStationId;
	/**
	 * 工作中心SN
	 */
	private String workStationSn;
	
	/**
	 * 工序ID
	 */
	private String groupId;

	/**
	 * 工序编码
	 */
	private String groupCode;
	
	/**
	 * 制令单ID
	 */
	private String moNumberId;
	
	/**
	 * 制令单号
	 */
	private String moNumber;

	/**
	 * 组件信息主键
	 */
	private String keypId;
	/***
	 * 新的组件SN
	 */
	private String newKeypSn;
	
	/**
	 * 是否投入
	 */
	private String isInput;
	/***
	 * 下一工序ID
	 */
	private String nextGroupId;
	/***
	 * 打印机下拉框值
	 */
	private String printDeviceVal;
	
	private String assySeq;
	
	/***
	 * 不良代码
	 */
	private String errorCode;

	public String getKeypId() {
		return keypId;
	}

	public void setKeypId(String keypId) {
		this.keypId = keypId;
	}

	public String getNewKeypSn() {
		return newKeypSn;
	}

	public void setNewKeypSn(String newKeypSn) {
		this.newKeypSn = newKeypSn;
	}

	public String getMoNumber() {
		return moNumber;
	}

	public void setMoNumber(String moNumber) {
		this.moNumber = moNumber;
	}

	public String getMoNumberId() {
		return moNumberId;
	}

	public void setMoNumberId(String moNumberId) {
		this.moNumberId = moNumberId;
	}

	public String getGroupId() {
		return groupId;
	}

	public void setGroupId(String groupId) {
		this.groupId = groupId;
	}

	public String getGroupCode() {
		return groupCode;
	}

	public void setGroupCode(String groupCode) {
		this.groupCode = groupCode;
	}

	public String getModelCodeId() {
		return modelCodeId;
	}

	public void setModelCodeId(String modelCodeId) {
		this.modelCodeId = modelCodeId;
	}

	public String getProSn() {
		return proSn;
	}

	public void setProSn(String proSn) {
		this.proSn = proSn;
	}

	public String getWorkStationId() {
		return workStationId;
	}

	public void setWorkStationId(String workStationId) {
		this.workStationId = workStationId;
	}

	public String getWorkStationSn() {
		return workStationSn;
	}

	public void setWorkStationSn(String workStationSn) {
		this.workStationSn = workStationSn;
	}

	public String getScanSn() {
		return scanSn;
	}

	public void setScanSn(String scanSn) {
		this.scanSn = scanSn;
	}

	public String getIsInput() {
		return isInput;
	}

	public void setIsInput(String isInput) {
		this.isInput = isInput;
	}

	public String getNextGroupId() {
		return nextGroupId;
	}

	public void setNextGroupId(String nextGroupId) {
		this.nextGroupId = nextGroupId;
	}

	public String getErrorCode() {
		return errorCode;
	}

	public void setErrorCode(String errorCode) {
		this.errorCode = errorCode;
	}

	public String getPrintDeviceVal() {
		return printDeviceVal;
	}

	public void setPrintDeviceVal(String printDeviceVal) {
		this.printDeviceVal = printDeviceVal;
	}

	public String getAssySeq() {
		return assySeq;
	}

	public void setAssySeq(String assySeq) {
		this.assySeq = assySeq;
	}
	
	
	
}


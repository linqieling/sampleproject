package moredev.productionctrl.packmanage.packoperation.model.vo;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

public class TechItemDetailDto  implements Serializable {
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
	 * 组立顺序
	 */
	private BigDecimal assySeq;
	/**
	 * 条码规则
	 */
	private String barcodeRule;

	/**
	 * 管控数量
	 */
	private BigDecimal controlQty;
	/**
	 * 物料料号
	 */
	private String itemCode;
	/**
	 * 物料来源
	 */
	private String itemSource;
	/**
	 * 物料类型
	 */
	private String itemType;
	/**
	 * 备注
	 */
	private String memo;
	/**
	 * 管控提示
	 */
	private String tipsMsg;
	/**
	 * 主表ID
	 */
	private String tiId;
	/**
	 * 使用次数
	 */
	private BigDecimal useQty;
	/**
	 * 物料名称
	 */
	private String t2itemName;
	/**
	 * 物料规格
	 */
	private String t2itemSpec;

	/****************** 业务参数部分 *******************/
	/**
	 * 物料SN
	 */
	private String sn;
	/**
	 * 组装件SN
	 */
	private String keypSn;
	/**
	 * 生产组装明细信息
	 */
	List<WipKeypInfoDto> wipKeypInfoList;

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

	public BigDecimal getAssySeq() {
		return assySeq;
	}

	public String getBarcodeRule() {
		return barcodeRule;
	}

	public BigDecimal getControlQty() {
		return controlQty;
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

	public String getMemo() {
		return memo;
	}

	public String getTipsMsg() {
		return tipsMsg;
	}

	public String getTiId() {
		return tiId;
	}

	public BigDecimal getUseQty() {
		return useQty;
	}

	public String getT2itemName() {
		return t2itemName;
	}

	public String getT2itemSpec() {
		return t2itemSpec;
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

	public void setAssySeq(BigDecimal assySeq) {
		this.assySeq = assySeq;
	}

	public void setBarcodeRule(String barcodeRule) {
		this.barcodeRule = barcodeRule;
	}

	public void setControlQty(BigDecimal controlQty) {
		this.controlQty = controlQty;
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

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public void setTipsMsg(String tipsMsg) {
		this.tipsMsg = tipsMsg;
	}

	public void setTiId(String tiId) {
		this.tiId = tiId;
	}

	public void setUseQty(BigDecimal useQty) {
		this.useQty = useQty;
	}

	public void setT2itemName(String t2itemName) {
		this.t2itemName = t2itemName;
	}

	public void setT2itemSpec(String t2itemSpec) {
		this.t2itemSpec = t2itemSpec;
	}

	public String getSn() {
		return sn;
	}

	public void setSn(String sn) {
		this.sn = sn;
	}

	public List<WipKeypInfoDto> getWipKeypInfoList() {
		return wipKeypInfoList;
	}

	public void setWipKeypInfoList(List<WipKeypInfoDto> wipKeypInfoList) {
		this.wipKeypInfoList = wipKeypInfoList;
	}

	public String getKeypSn() {
		return keypSn;
	}

	public void setKeypSn(String keypSn) {
		this.keypSn = keypSn;
	}

}

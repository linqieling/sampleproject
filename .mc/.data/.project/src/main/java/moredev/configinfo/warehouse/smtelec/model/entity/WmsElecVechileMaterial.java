package moredev.configinfo.warehouse.smtelec.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：仓库电子周转料车物料信息表模型
 * @author wzy
 * 2024-02-25
 */
@Table("T_WMS_ELEC_VECHILE_MATERIAL")
@DataVersion
public class WmsElecVechileMaterial implements BaseDomain {

	/**
	* 主键
	*/
	@Column(name = "ID", pk = true)
	@JsonProperty("id")
	private String id;
	/**
	* 部门
	*/
	@Column(name = "DEPT_ID")
	@JsonProperty("deptId")
	private String deptId;
	/**
	* 创建人
	*/
	@Column(name = "CREATE_USER")
	@JsonProperty("createUser")
	private String createUser;
	/**
	* 创建时间
	*/
	@Column(name = "CREATE_TIME", setTimeWhenInsert = true)
	@JsonProperty("createTime")
	private Date createTime;
	/**
	* 修改人
	*/
	@Column(name = "EDIT_USER")
	@JsonProperty("editUser")
	private String editUser;
	/**
	* 修改时间
	*/
	@Column(name = "EDIT_TIME", setTimeWhenUpdate = true)
	@JsonProperty("editTime")
	private Date editTime;
	/**
	* 组织机构
	*/
	@Column(name = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* TABLE_NO
	*/
	@Column(name = "TABLE_NO")
	@JsonProperty("tableNo")
	private BigDecimal tableNo;
	/**
	* 是否TRAY盘
	*/
	@Column(name = "TRY_FLAG", defaultValue = "N")
	@JsonProperty("tryFlag")
	private String tryFlag;
	/**
	* 亮灯标识YN
	*/
	@Column(name = "LIGHT_FLAG", defaultValue = "N")
	@JsonProperty("lightFlag")
	private String lightFlag;
	/**
	* 右L：表示左  R：表示右  M：表中间
	*/
	@Column(name = "CHANEL_SN")
	@JsonProperty("chanelSn")
	private String chanelSn;
	/**
	* 设备序号
	*/
	@Column(name = "DEVICE_SEQ")
	@JsonProperty("deviceSeq")
	private String deviceSeq;
	/**
	* 物料料号
	*/
	@Column(name = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	* 物料数量
	*/
	@Column(name = "ITEM_NUM")
	@JsonProperty("itemNum")
	private BigDecimal itemNum;
	/**
	* 料盘尺寸（1---7吋，2--13吋，3：其他）
	*/
	@Column(name = "ITEM_SIZE")
	@JsonProperty("itemSize")
	private String itemSize;
	/**
	* 物料SN
	*/
	@Column(name = "ITEM_SN")
	@JsonProperty("itemSn")
	private String itemSn;
	/**
	* 料站
	*/
	@Column(name = "LOADPOINT")
	@JsonProperty("loadpoint")
	private String loadpoint;
	/**
	* 制令单
	*/
	@Column(name = "MO_NUMNBER")
	@JsonProperty("moNumnber")
	private String moNumnber;
	/**
	* 料站主表编码
	*/
	@Column(name = "MT_SN")
	@JsonProperty("mtSn")
	private String mtSn;
	/**
	* 出库单号
	*/
	@Column(name = "OUT_DOC")
	@JsonProperty("outDoc")
	private String outDoc;
	/**
	* 硬体编码
	*/
	@Column(name = "SHELF_SN")
	@JsonProperty("shelfSn")
	private String shelfSn;
	/**
	* 料车SN
	*/
	@Column(name = "SKIP_SN")
	@JsonProperty("skipSn")
	private String skipSn;
	/**
	* 货位编码
	*/
	@Column(name = "STORAGE_SN")
	@JsonProperty("storageSn")
	private String storageSn;
	/**
	* 物料ID
	*/
	@Column(name = "ITEM_CODE_ID")
	@JsonProperty("itemCodeId")
	private String itemCodeId;
	/**
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION", defaultValue = "0")
	@JsonProperty("dataVersion")
	private Long dataVersion;

	@Override
	public String getId() {
		return this.id;
	}

	@Override
	public void setId(String id) {
		this.id = id;
	}

	@Override
	public String getDeptId() {
		return this.deptId;
	}

	@Override
	public void setDeptId(String deptId) {
		this.deptId = deptId;
	}

	@Override
	public String getCreateUser() {
		return this.createUser;
	}

	@Override
	public void setCreateUser(String createUser) {
		this.createUser = createUser;
	}

	@Override
	public Date getCreateTime() {
		return this.createTime;
	}

	@Override
	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	@Override
	public String getEditUser() {
		return this.editUser;
	}

	@Override
	public void setEditUser(String editUser) {
		this.editUser = editUser;
	}

	@Override
	public Date getEditTime() {
		return this.editTime;
	}

	@Override
	public void setEditTime(Date editTime) {
		this.editTime = editTime;
	}

	@Override
	public String getDataAuth() {
		return this.dataAuth;
	}

	@Override
	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public BigDecimal getTableNo() {
		return this.tableNo;
	}

	public void setTableNo(BigDecimal tableNo) {
		this.tableNo = tableNo;
	}

	public String getTryFlag() {
		return this.tryFlag;
	}

	public void setTryFlag(String tryFlag) {
		this.tryFlag = tryFlag;
	}

	public String getLightFlag() {
		return this.lightFlag;
	}

	public void setLightFlag(String lightFlag) {
		this.lightFlag = lightFlag;
	}

	public String getChanelSn() {
		return this.chanelSn;
	}

	public void setChanelSn(String chanelSn) {
		this.chanelSn = chanelSn;
	}

	public String getDeviceSeq() {
		return this.deviceSeq;
	}

	public void setDeviceSeq(String deviceSeq) {
		this.deviceSeq = deviceSeq;
	}

	public String getItemCode() {
		return this.itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public BigDecimal getItemNum() {
		return this.itemNum;
	}

	public void setItemNum(BigDecimal itemNum) {
		this.itemNum = itemNum;
	}

	public String getItemSize() {
		return this.itemSize;
	}

	public void setItemSize(String itemSize) {
		this.itemSize = itemSize;
	}

	public String getItemSn() {
		return this.itemSn;
	}

	public void setItemSn(String itemSn) {
		this.itemSn = itemSn;
	}

	public String getLoadpoint() {
		return this.loadpoint;
	}

	public void setLoadpoint(String loadpoint) {
		this.loadpoint = loadpoint;
	}

	public String getMoNumnber() {
		return this.moNumnber;
	}

	public void setMoNumnber(String moNumnber) {
		this.moNumnber = moNumnber;
	}

	public String getMtSn() {
		return this.mtSn;
	}

	public void setMtSn(String mtSn) {
		this.mtSn = mtSn;
	}

	public String getOutDoc() {
		return this.outDoc;
	}

	public void setOutDoc(String outDoc) {
		this.outDoc = outDoc;
	}

	public String getShelfSn() {
		return this.shelfSn;
	}

	public void setShelfSn(String shelfSn) {
		this.shelfSn = shelfSn;
	}

	public String getSkipSn() {
		return this.skipSn;
	}

	public void setSkipSn(String skipSn) {
		this.skipSn = skipSn;
	}

	public String getStorageSn() {
		return this.storageSn;
	}

	public void setStorageSn(String storageSn) {
		this.storageSn = storageSn;
	}

	public String getItemCodeId() {
		return this.itemCodeId;
	}

	public void setItemCodeId(String itemCodeId) {
		this.itemCodeId = itemCodeId;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}
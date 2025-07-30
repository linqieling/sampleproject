package moredev.wmsinfo.receivemanagement.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：入库单物料SN详情表模型
 * @author lgh
 * 2024-04-24
 */
@Table("T_WMS_RECEIVE_DETAIL")
@DataVersion
public class WmsReceiveDetail implements BaseDomain {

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
	* 入库单号
	*/
	@Column(name = "DOC_NO")
	@JsonProperty("docNo")
	private String docNo;
	/**
	* 物料列表ID
	*/
	@Column(name = "ITEM_ID")
	@JsonProperty("itemId")
	private String itemId;
	/**
	* 物料SN
	*/
	@Column(name = "ITEM_SN")
	@JsonProperty("itemSn")
	private String itemSn;
	/**
	* 物料批次
	*/
	@Column(name = "ITEM_LOT")
	@JsonProperty("itemLot")
	private String itemLot;
	/**
	* 物料料号
	*/
	@Column(name = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	* 物料数量
	*/
	@Column(name = "ITEM_QTY")
	@JsonProperty("itemQty")
	private BigDecimal itemQty;
	/**
	* 交接时间
	*/
	@Column(name = "HANDOVER_TIME")
	@JsonProperty("handoverTime")
	private Date handoverTime;
	/**
	* 交接人
	*/
	@Column(name = "HANDOVER_EMP")
	@JsonProperty("handoverEmp")
	private String handoverEmp;
	/**
	* 回传ERP状态ERP_STATUS1未回传2回传成功3回传失败4回传中
	*/
	@Column(name = "ERP_STATUS", defaultValue = "1")
	@JsonProperty("erpStatus")
	private String erpStatus;
	/**
	* 回传时间
	*/
	@Column(name = "ERP_TIME")
	@JsonProperty("erpTime")
	private Date erpTime;
	/**
	* ERP消息
	*/
	@Column(name = "ERP_MSG")
	@JsonProperty("erpMsg")
	private String erpMsg;
	/**
	* 一级容器
	*/
	@Column(name = "PACK_FIRST")
	@JsonProperty("packFirst")
	private String packFirst;
	/**
	* 二级容器
	*/
	@Column(name = "PACK_SECOND")
	@JsonProperty("packSecond")
	private String packSecond;
	/**
	* 三级容器
	*/
	@Column(name = "PACK_THIRD")
	@JsonProperty("packThird")
	private String packThird;
	/**
	* 四级容器
	*/
	@Column(name = "PACK_FORTH")
	@JsonProperty("packForth")
	private String packForth;
	/**
	* 备注
	*/
	@Column(name = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* ERP回传失败重次数
	*/
	@Column(name = "ERP_RETRY_TIMES", defaultValue = "0")
	@JsonProperty("erpRetryTimes")
	private BigDecimal erpRetryTimes;
	/**
	* 仓库编码
	*/
	@Column(name = "WH_CODE")
	@JsonProperty("whCode")
	private String whCode;
	/**
	* 库区编码
	*/
	@Column(name = "DISTRICT_CODE")
	@JsonProperty("districtCode")
	private String districtCode;
	/**
	* 库位编码
	*/
	@Column(name = "STORAGE_CODE")
	@JsonProperty("storageCode")
	private String storageCode;
	/**
	* 关联库位时间
	*/
	@Column(name = "RELA_STORAGE_TIME")
	@JsonProperty("relaStorageTime")
	private Date relaStorageTime;
	/**
	* 入库单ID
	*/
	@Column(name = "RECEIVE_DOC_ID")
	@JsonProperty("receiveDocId")
	private String receiveDocId;
	/**
	* 项次
	*/
	@Column(name = "ITEM_NUM")
	@JsonProperty("itemNum")
	private BigDecimal itemNum;
	/**
	* 物料ID
	*/
	@Column(name = "ITEM_CODE_ID")
	@JsonProperty("itemCodeId")
	private String itemCodeId;
	/**
	* 仓库ID
	*/
	@Column(name = "WH_ID")
	@JsonProperty("whId")
	private String whId;
	/**
	* 库区ID
	*/
	@Column(name = "DISTRICT_ID")
	@JsonProperty("districtId")
	private String districtId;
	/**
	* 库位ID
	*/
	@Column(name = "STORAGE_ID")
	@JsonProperty("storageId")
	private String storageId;
	/**
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION", defaultValue = "0")
	@JsonProperty("dataVersion")
	private Long dataVersion;
	/**
	* 上架标志
	*/
	@Column(name = "LISTING_SIGN", defaultValue = "N")
	@JsonProperty("listingSign")
	private String listingSign;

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

	public String getDocNo() {
		return this.docNo;
	}

	public void setDocNo(String docNo) {
		this.docNo = docNo;
	}

	public String getItemId() {
		return this.itemId;
	}

	public void setItemId(String itemId) {
		this.itemId = itemId;
	}

	public String getItemSn() {
		return this.itemSn;
	}

	public void setItemSn(String itemSn) {
		this.itemSn = itemSn;
	}

	public String getItemLot() {
		return this.itemLot;
	}

	public void setItemLot(String itemLot) {
		this.itemLot = itemLot;
	}

	public String getItemCode() {
		return this.itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public BigDecimal getItemQty() {
		return this.itemQty;
	}

	public void setItemQty(BigDecimal itemQty) {
		this.itemQty = itemQty;
	}

	public Date getHandoverTime() {
		return this.handoverTime;
	}

	public void setHandoverTime(Date handoverTime) {
		this.handoverTime = handoverTime;
	}

	public String getHandoverEmp() {
		return this.handoverEmp;
	}

	public void setHandoverEmp(String handoverEmp) {
		this.handoverEmp = handoverEmp;
	}

	public String getErpStatus() {
		return this.erpStatus;
	}

	public void setErpStatus(String erpStatus) {
		this.erpStatus = erpStatus;
	}

	public Date getErpTime() {
		return this.erpTime;
	}

	public void setErpTime(Date erpTime) {
		this.erpTime = erpTime;
	}

	public String getErpMsg() {
		return this.erpMsg;
	}

	public void setErpMsg(String erpMsg) {
		this.erpMsg = erpMsg;
	}

	public String getPackFirst() {
		return this.packFirst;
	}

	public void setPackFirst(String packFirst) {
		this.packFirst = packFirst;
	}

	public String getPackSecond() {
		return this.packSecond;
	}

	public void setPackSecond(String packSecond) {
		this.packSecond = packSecond;
	}

	public String getPackThird() {
		return this.packThird;
	}

	public void setPackThird(String packThird) {
		this.packThird = packThird;
	}

	public String getPackForth() {
		return this.packForth;
	}

	public void setPackForth(String packForth) {
		this.packForth = packForth;
	}

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public BigDecimal getErpRetryTimes() {
		return this.erpRetryTimes;
	}

	public void setErpRetryTimes(BigDecimal erpRetryTimes) {
		this.erpRetryTimes = erpRetryTimes;
	}

	public String getWhCode() {
		return this.whCode;
	}

	public void setWhCode(String whCode) {
		this.whCode = whCode;
	}

	public String getDistrictCode() {
		return this.districtCode;
	}

	public void setDistrictCode(String districtCode) {
		this.districtCode = districtCode;
	}

	public String getStorageCode() {
		return this.storageCode;
	}

	public void setStorageCode(String storageCode) {
		this.storageCode = storageCode;
	}

	public Date getRelaStorageTime() {
		return this.relaStorageTime;
	}

	public void setRelaStorageTime(Date relaStorageTime) {
		this.relaStorageTime = relaStorageTime;
	}

	public String getReceiveDocId() {
		return this.receiveDocId;
	}

	public void setReceiveDocId(String receiveDocId) {
		this.receiveDocId = receiveDocId;
	}

	public BigDecimal getItemNum() {
		return this.itemNum;
	}

	public void setItemNum(BigDecimal itemNum) {
		this.itemNum = itemNum;
	}

	public String getItemCodeId() {
		return this.itemCodeId;
	}

	public void setItemCodeId(String itemCodeId) {
		this.itemCodeId = itemCodeId;
	}

	public String getWhId() {
		return this.whId;
	}

	public void setWhId(String whId) {
		this.whId = whId;
	}

	public String getDistrictId() {
		return this.districtId;
	}

	public void setDistrictId(String districtId) {
		this.districtId = districtId;
	}

	public String getStorageId() {
		return this.storageId;
	}

	public void setStorageId(String storageId) {
		this.storageId = storageId;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}

	public String getListingSign() {
		return this.listingSign;
	}

	public void setListingSign(String listingSign) {
		this.listingSign = listingSign;
	}


}
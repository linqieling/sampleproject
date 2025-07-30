package moredev.wmsinfo.wmsmanage.itemlock.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：仓库备料亮灯中间信息表模型
 * @author lj
 * 2024-05-28
 */
@Table("T_WMS_MID_LIGHT_INFO")
@DataVersion
public class WmsMidLightInfo implements BaseDomain {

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
	* 备料单号
	*/
	@Column(name = "DOC_NO")
	@JsonProperty("docNo")
	private String docNo;
	/**
	* 物料SN
	*/
	@Column(name = "ITEM_SN")
	@JsonProperty("itemSn")
	private String itemSn;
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
	* 仓库代码
	*/
	@Column(name = "WH_CODE")
	@JsonProperty("whCode")
	private String whCode;
	/**
	* 库区代码
	*/
	@Column(name = "DISTRICT_CODE")
	@JsonProperty("districtCode")
	private String districtCode;
	/**
	* 库位代码
	*/
	@Column(name = "STORAGE_CODE")
	@JsonProperty("storageCode")
	private String storageCode;
	/**
	* 货架硬体编码
	*/
	@Column(name = "SHELF_SN")
	@JsonProperty("shelfSn")
	private String shelfSn;
	/**
	* 货架服务IP
	*/
	@Column(name = "SHELF_IP")
	@JsonProperty("shelfIp")
	private String shelfIp;
	/**
	* 备注
	*/
	@Column(name = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* 最后物料标志
	*/
	@Column(name = "IS_LAST")
	@JsonProperty("isLast")
	private String isLast;
	/**
	* 拆分数量
	*/
	@Column(name = "SPLIT_QTY")
	@JsonProperty("splitQty")
	private BigDecimal splitQty;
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
	/**
	* 物料批次
	*/
	@Column(name = "ITEM_LOT")
	@JsonProperty("itemLot")
	private String itemLot;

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

	public String getItemSn() {
		return this.itemSn;
	}

	public void setItemSn(String itemSn) {
		this.itemSn = itemSn;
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

	public String getShelfSn() {
		return this.shelfSn;
	}

	public void setShelfSn(String shelfSn) {
		this.shelfSn = shelfSn;
	}

	public String getShelfIp() {
		return this.shelfIp;
	}

	public void setShelfIp(String shelfIp) {
		this.shelfIp = shelfIp;
	}

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public String getIsLast() {
		return this.isLast;
	}

	public void setIsLast(String isLast) {
		this.isLast = isLast;
	}

	public BigDecimal getSplitQty() {
		return this.splitQty;
	}

	public void setSplitQty(BigDecimal splitQty) {
		this.splitQty = splitQty;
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

	public String getItemLot() {
		return this.itemLot;
	}

	public void setItemLot(String itemLot) {
		this.itemLot = itemLot;
	}


}
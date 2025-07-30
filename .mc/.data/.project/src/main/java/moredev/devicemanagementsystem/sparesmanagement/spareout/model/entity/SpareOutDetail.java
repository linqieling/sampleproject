package moredev.devicemanagementsystem.sparesmanagement.spareout.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
 * 描述：PM_备品领用明细信息表模型
 * @author gyx
 * 2023-11-13
 */
@Table("T_SPARE_OUT_DETAIL")
@DataVersion
public class SpareOutDetail implements BaseDomain {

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
	* 归还数量
	*/
	@Column(name = "BACK_NUM")
	@JsonProperty("backNum")
	private String backNum;
	/**
	* 已归还数量
	*/
	@Column(name = "ISBACK_NUM")
	@JsonProperty("isbackNum")
	private String isbackNum;
	/**
	* 最后归还时间
	*/
	@Column(name = "LAST_TIME")
	@JsonProperty("lastTime")
	private Date lastTime;
	/**
	* 备件规格
	*/
	@Column(name = "SPARE_SPEC")
	@JsonProperty("spareSpec")
	private String spareSpec;
	/**
	* 领用单号
	*/
	@Column(name = "DOC_NUM")
	@JsonProperty("docNum")
	private String docNum;
	/**
	* 实际领用数量
	*/
	@Column(name = "REAL_RECEIVE")
	@JsonProperty("realReceive")
	private String realReceive;
	/**
	* 领用数量
	*/
	@Column(name = "RECEIVE_NUM")
	@JsonProperty("receiveNum")
	private String receiveNum;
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
	@Column(name = "ITEM_NUM")
	@JsonProperty("itemNum")
	private BigDecimal itemNum;
	/**
	* 备件名称
	*/
	@Column(name = "SPARE_NAME")
	@JsonProperty("spareName")
	private String spareName;
	/**
	* 物料名称
	*/
	@Column(name = "ITEM_NAME")
	@JsonProperty("itemName")
	private String itemName;
	/**
	* 物料规格
	*/
	@Column(name = "ITEM_SPEC")
	@JsonProperty("itemSpec")
	private String itemSpec;
	/**
	* 领用单ID
	*/
	@Column(name = "SPARE_OUT_ID")
	@JsonProperty("spareOutId")
	private String spareOutId;
	/**
	* 库位
	*/
	@Column(name = "STOCK_SN")
	@JsonProperty("stockSn")
	private String stockSn;
	/**
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION", defaultValue = "0")
	@JsonProperty("dataVersion")
	private Long dataVersion;
	/**
	* 物料料号ID
	*/
	@Column(name = "ITEM_CODE_ID")
	@JsonProperty("itemCodeId")
	private String itemCodeId;
	/**
	* 备件分类
	*/
	@BussVirtualColumn(alias = "ITEM_ATTR")
	@JsonProperty("itemAttr")
	private String itemAttr;
	/**
	* 入库数量
	*/
	@BussVirtualColumn(alias = "STOCKIN_NUM")
	@JsonProperty("stockinNum")
	private String stockinNum;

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

	public String getBackNum() {
		return this.backNum;
	}

	public void setBackNum(String backNum) {
		this.backNum = backNum;
	}

	public String getIsbackNum() {
		return this.isbackNum;
	}

	public void setIsbackNum(String isbackNum) {
		this.isbackNum = isbackNum;
	}

	public Date getLastTime() {
		return this.lastTime;
	}

	public void setLastTime(Date lastTime) {
		this.lastTime = lastTime;
	}

	public String getSpareSpec() {
		return this.spareSpec;
	}

	public void setSpareSpec(String spareSpec) {
		this.spareSpec = spareSpec;
	}

	public String getDocNum() {
		return this.docNum;
	}

	public void setDocNum(String docNum) {
		this.docNum = docNum;
	}

	public String getRealReceive() {
		return this.realReceive;
	}

	public void setRealReceive(String realReceive) {
		this.realReceive = realReceive;
	}

	public String getReceiveNum() {
		return this.receiveNum;
	}

	public void setReceiveNum(String receiveNum) {
		this.receiveNum = receiveNum;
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

	public BigDecimal getItemNum() {
		return this.itemNum;
	}

	public void setItemNum(BigDecimal itemNum) {
		this.itemNum = itemNum;
	}

	public String getSpareName() {
		return this.spareName;
	}

	public void setSpareName(String spareName) {
		this.spareName = spareName;
	}

	public String getItemName() {
		return this.itemName;
	}

	public void setItemName(String itemName) {
		this.itemName = itemName;
	}

	public String getItemSpec() {
		return this.itemSpec;
	}

	public void setItemSpec(String itemSpec) {
		this.itemSpec = itemSpec;
	}

	public String getSpareOutId() {
		return this.spareOutId;
	}

	public void setSpareOutId(String spareOutId) {
		this.spareOutId = spareOutId;
	}

	public String getStockSn() {
		return this.stockSn;
	}

	public void setStockSn(String stockSn) {
		this.stockSn = stockSn;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}

	public String getItemCodeId() {
		return this.itemCodeId;
	}

	public void setItemCodeId(String itemCodeId) {
		this.itemCodeId = itemCodeId;
	}

	public String getItemAttr() {
		return this.itemAttr;
	}

	public void setItemAttr(String itemAttr) {
		this.itemAttr = itemAttr;
	}

	public String getStockinNum() {
		return this.stockinNum;
	}

	public void setStockinNum(String stockinNum) {
		this.stockinNum = stockinNum;
	}


}
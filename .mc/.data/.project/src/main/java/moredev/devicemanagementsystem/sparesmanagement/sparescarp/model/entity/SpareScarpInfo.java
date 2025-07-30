package moredev.devicemanagementsystem.sparesmanagement.sparescarp.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：PM_备品报废信息表模型
 * @author zy
 * 2024-02-25
 */
@Table("T_SPARE_SCARP_INFO")
@DataVersion
public class SpareScarpInfo implements BaseDomain {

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
	* 物料SN
	*/
	@Column(name = "ITEM_SN")
	@JsonProperty("itemSn")
	private String itemSn;
	/**
	* 报废备注
	*/
	@Column(name = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* 生产日期
	*/
	@Column(name = "PRODUCE_DATE")
	@JsonProperty("produceDate")
	private Date produceDate;
	/**
	* 入库操作员
	*/
	@Column(name = "RECEIVE_EMP")
	@JsonProperty("receiveEmp")
	private String receiveEmp;
	/**
	* 入库时间
	*/
	@Column(name = "RECEIVE_TIME")
	@JsonProperty("receiveTime")
	private Date receiveTime;
	/**
	* 报废日期
	*/
	@Column(name = "SCRAP_TIME")
	@JsonProperty("scrapTime")
	private Date scrapTime;
	/**
	* 报废方式
	*/
	@Column(name = "SCRAP_TYPE")
	@JsonProperty("scrapType")
	private String scrapType;
	/**
	* 新增方式
	*/
	@Column(name = "ADD_TYPE")
	@JsonProperty("addType")
	private String addType;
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
	* 仓库
	*/
	@Column(name = "WH_CODE")
	@JsonProperty("whCode")
	private String whCode;
	/**
	* 非关联仓库
	*/
	@Column(name = "STOCK_CODE")
	@JsonProperty("stockCode")
	private String stockCode;
	/**
	* 库区
	*/
	@Column(name = "STOCK_AREA")
	@JsonProperty("stockArea")
	private String stockArea;
	/**
	* 库位
	*/
	@Column(name = "STOCK_SN")
	@JsonProperty("stockSn")
	private String stockSn;
	/**
	* 物料料号ID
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
	* 状态
	*/
	@Column(name = "STATUS")
	@JsonProperty("status")
	private String status;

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

	public String getItemSn() {
		return this.itemSn;
	}

	public void setItemSn(String itemSn) {
		this.itemSn = itemSn;
	}

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public Date getProduceDate() {
		return this.produceDate;
	}

	public void setProduceDate(Date produceDate) {
		this.produceDate = produceDate;
	}

	public String getReceiveEmp() {
		return this.receiveEmp;
	}

	public void setReceiveEmp(String receiveEmp) {
		this.receiveEmp = receiveEmp;
	}

	public Date getReceiveTime() {
		return this.receiveTime;
	}

	public void setReceiveTime(Date receiveTime) {
		this.receiveTime = receiveTime;
	}

	public Date getScrapTime() {
		return this.scrapTime;
	}

	public void setScrapTime(Date scrapTime) {
		this.scrapTime = scrapTime;
	}

	public String getScrapType() {
		return this.scrapType;
	}

	public void setScrapType(String scrapType) {
		this.scrapType = scrapType;
	}

	public String getAddType() {
		return this.addType;
	}

	public void setAddType(String addType) {
		this.addType = addType;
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

	public String getWhCode() {
		return this.whCode;
	}

	public void setWhCode(String whCode) {
		this.whCode = whCode;
	}

	public String getStockCode() {
		return this.stockCode;
	}

	public void setStockCode(String stockCode) {
		this.stockCode = stockCode;
	}

	public String getStockArea() {
		return this.stockArea;
	}

	public void setStockArea(String stockArea) {
		this.stockArea = stockArea;
	}

	public String getStockSn() {
		return this.stockSn;
	}

	public void setStockSn(String stockSn) {
		this.stockSn = stockSn;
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

	public String getStatus() {
		return this.status;
	}

	public void setStatus(String status) {
		this.status = status;
	}


}
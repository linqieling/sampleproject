package moredev.devicemanagementsystem.sparesmanagement.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：PM_备品库存汇总信息表模型
 * @author orcladmin
 * 2024-02-25
 */
@Table("T_SPARE_TOTAL")
@DataVersion
public class SpareTotal implements BaseDomain {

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
	* 批量库存
	*/
	@Column(name = "LOT_NUM")
	@JsonProperty("lotNum")
	private BigDecimal lotNum;
	/**
	* 生产日期
	*/
	@Column(name = "PRODUCE_DATE")
	@JsonProperty("produceDate")
	private Date produceDate;
	/**
	* 收料人
	*/
	@Column(name = "RECEIVE_EMP")
	@JsonProperty("receiveEmp")
	private String receiveEmp;
	/**
	* 收料时间
	*/
	@Column(name = "RECEIVE_TIME")
	@JsonProperty("receiveTime")
	private Date receiveTime;
	/**
	* 安全库存
	*/
	@Column(name = "SAFETY_NUM")
	@JsonProperty("safetyNum")
	private BigDecimal safetyNum;
	/**
	* 个体库存
	*/
	@Column(name = "SINGLE_NUM")
	@JsonProperty("singleNum")
	private BigDecimal singleNum;
	/**
	* 库存数量
	*/
	@Column(name = "STOCK_NUM")
	@JsonProperty("stockNum")
	private BigDecimal stockNum;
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

	public BigDecimal getLotNum() {
		return this.lotNum;
	}

	public void setLotNum(BigDecimal lotNum) {
		this.lotNum = lotNum;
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

	public BigDecimal getSafetyNum() {
		return this.safetyNum;
	}

	public void setSafetyNum(BigDecimal safetyNum) {
		this.safetyNum = safetyNum;
	}

	public BigDecimal getSingleNum() {
		return this.singleNum;
	}

	public void setSingleNum(BigDecimal singleNum) {
		this.singleNum = singleNum;
	}

	public BigDecimal getStockNum() {
		return this.stockNum;
	}

	public void setStockNum(BigDecimal stockNum) {
		this.stockNum = stockNum;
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
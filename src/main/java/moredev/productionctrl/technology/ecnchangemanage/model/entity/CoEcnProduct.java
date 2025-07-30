package moredev.productionctrl.technology.ecnchangemanage.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：PM_ECN产品信息表模型
 * @author hys1
 * 2024-02-25
 */
@Table("T_CO_ECN_PRODUCT")
@DataVersion
public class CoEcnProduct implements BaseDomain {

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
	* ECN_ID
	*/
	@Column(name = "ECN_ID")
	@JsonProperty("ecnId")
	private String ecnId;
	/**
	* 出货统计日期
	*/
	@Column(name = "OUT_DATE")
	@JsonProperty("outDate")
	private Date outDate;
	/**
	* 出货处理方式
	*/
	@Column(name = "OUT_HANDEL")
	@JsonProperty("outHandel")
	private String outHandel;
	/**
	* 出货数量
	*/
	@Column(name = "OUT_QTY")
	@JsonProperty("outQty")
	private BigDecimal outQty;
	/**
	* 在库统计日期
	*/
	@Column(name = "STOCK_DATE")
	@JsonProperty("stockDate")
	private Date stockDate;
	/**
	* 在库处理方式
	*/
	@Column(name = "STOCK_HANDEL")
	@JsonProperty("stockHandel")
	private String stockHandel;
	/**
	* 在库数量
	*/
	@Column(name = "STOCK_QTY")
	@JsonProperty("stockQty")
	private BigDecimal stockQty;
	/**
	* 在制统计日期
	*/
	@Column(name = "WIP_DATE")
	@JsonProperty("wipDate")
	private Date wipDate;
	/**
	* 在制处理方式
	*/
	@Column(name = "WIP_HANDEL")
	@JsonProperty("wipHandel")
	private String wipHandel;
	/**
	* 在制数量
	*/
	@Column(name = "WIP_QTY")
	@JsonProperty("wipQty")
	private BigDecimal wipQty;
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

	public String getEcnId() {
		return this.ecnId;
	}

	public void setEcnId(String ecnId) {
		this.ecnId = ecnId;
	}

	public Date getOutDate() {
		return this.outDate;
	}

	public void setOutDate(Date outDate) {
		this.outDate = outDate;
	}

	public String getOutHandel() {
		return this.outHandel;
	}

	public void setOutHandel(String outHandel) {
		this.outHandel = outHandel;
	}

	public BigDecimal getOutQty() {
		return this.outQty;
	}

	public void setOutQty(BigDecimal outQty) {
		this.outQty = outQty;
	}

	public Date getStockDate() {
		return this.stockDate;
	}

	public void setStockDate(Date stockDate) {
		this.stockDate = stockDate;
	}

	public String getStockHandel() {
		return this.stockHandel;
	}

	public void setStockHandel(String stockHandel) {
		this.stockHandel = stockHandel;
	}

	public BigDecimal getStockQty() {
		return this.stockQty;
	}

	public void setStockQty(BigDecimal stockQty) {
		this.stockQty = stockQty;
	}

	public Date getWipDate() {
		return this.wipDate;
	}

	public void setWipDate(Date wipDate) {
		this.wipDate = wipDate;
	}

	public String getWipHandel() {
		return this.wipHandel;
	}

	public void setWipHandel(String wipHandel) {
		this.wipHandel = wipHandel;
	}

	public BigDecimal getWipQty() {
		return this.wipQty;
	}

	public void setWipQty(BigDecimal wipQty) {
		this.wipQty = wipQty;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}
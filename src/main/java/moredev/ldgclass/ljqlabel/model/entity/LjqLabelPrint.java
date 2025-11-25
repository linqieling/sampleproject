package moredev.ldgclass.ljqlabel.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：连接器标签打印记录模型
 * @author diguang.li
 * 2025-11-21
 */
@Table("T_LJQ_LABEL_PRINT")
@DataVersion
public class LjqLabelPrint implements BaseDomain {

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
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION", defaultValue = "0")
	@JsonProperty("dataVersion")
	private Long dataVersion;
	/**
	* 标签SN
	*/
	@Column(name = "PRODUCTION_SN")
	@JsonProperty("productionSn")
	private String productionSn;
	/**
	* 零件
	*/
	@Column(name = "PRODUCTION_ITEM")
	@JsonProperty("productionItem")
	private String productionItem;
	/**
	* 数量
	*/
	@Column(name = "PRODUCTION_NUM")
	@JsonProperty("productionNum")
	private BigDecimal productionNum;
	/**
	* 日期(批次)
	*/
	@Column(name = "PRODUCT_DATE")
	@JsonProperty("productDate")
	private Date productDate;
	/**
	* 接头数量
	*/
	@Column(name = "CONTACT_NUM")
	@JsonProperty("contactNum")
	private BigDecimal contactNum;
	/**
	* 冲压日期
	*/
	@Column(name = "PUNCH_DATE")
	@JsonProperty("punchDate")
	private Date punchDate;
	/**
	* 对应盘号
	*/
	@Column(name = "PALLET_NO")
	@JsonProperty("palletNo")
	private String palletNo;
	/**
	* 订单号
	*/
	@Column(name = "ORDER_NO")
	@JsonProperty("orderNo")
	private String orderNo;
	/**
	* 打印模板
	*/
	@Column(name = "LABEL_TEMPLATE")
	@JsonProperty("labelTemplate")
	private String labelTemplate;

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

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}

	public String getProductionSn() {
		return this.productionSn;
	}

	public void setProductionSn(String productionSn) {
		this.productionSn = productionSn;
	}

	public String getProductionItem() {
		return this.productionItem;
	}

	public void setProductionItem(String productionItem) {
		this.productionItem = productionItem;
	}

	public BigDecimal getProductionNum() {
		return this.productionNum;
	}

	public void setProductionNum(BigDecimal productionNum) {
		this.productionNum = productionNum;
	}

	public Date getProductDate() {
		return this.productDate;
	}

	public void setProductDate(Date productDate) {
		this.productDate = productDate;
	}

	public BigDecimal getContactNum() {
		return this.contactNum;
	}

	public void setContactNum(BigDecimal contactNum) {
		this.contactNum = contactNum;
	}

	public Date getPunchDate() {
		return this.punchDate;
	}

	public void setPunchDate(Date punchDate) {
		this.punchDate = punchDate;
	}

	public String getPalletNo() {
		return this.palletNo;
	}

	public void setPalletNo(String palletNo) {
		this.palletNo = palletNo;
	}

	public String getOrderNo() {
		return this.orderNo;
	}

	public void setOrderNo(String orderNo) {
		this.orderNo = orderNo;
	}

	public String getLabelTemplate() {
		return this.labelTemplate;
	}

	public void setLabelTemplate(String labelTemplate) {
		this.labelTemplate = labelTemplate;
	}


}
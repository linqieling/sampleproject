package moredev.mesinfo.productionplan.productiontasks.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：PM_工单号段信息模型
 * @author gyh
 * 2024-02-25
 */
@Table("T_PM_PROJECT_SN")
@DataVersion
public class PmProjectSn implements BaseDomain {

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
	* 箱号SN
	*/
	@Column(name = "BOX_SN")
	@JsonProperty("boxSn")
	private String boxSn;
	/**
	* 备注
	*/
	@Column(name = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* 工单ID
	*/
	@Column(name = "PROJECT_ID")
	@JsonProperty("projectId")
	private String projectId;
	/**
	* 产品SN
	*/
	@Column(name = "PRO_SN")
	@JsonProperty("proSn")
	private String proSn;
	/**
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION", defaultValue = "0")
	@JsonProperty("dataVersion")
	private Long dataVersion;
	/**
	* 产品料号
	*/
	@Column(name = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	* 数量
	*/
	@Column(name = "ITEM_SUM")
	@JsonProperty("itemSum")
	private BigDecimal itemSum;
	/**
	* 打印人
	*/
	@Column(name = "PRINT_USER")
	@JsonProperty("printUser")
	private String printUser;
	/**
	* 打印时间
	*/
	@Column(name = "PRINT_TIME")
	@JsonProperty("printTime")
	private Date printTime;
	/**
	* 重打人
	*/
	@Column(name = "REPRINT_USER")
	@JsonProperty("reprintUser")
	private String reprintUser;
	/**
	* 重打时间
	*/
	@Column(name = "REPRINT_TIME")
	@JsonProperty("reprintTime")
	private Date reprintTime;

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

	public String getBoxSn() {
		return this.boxSn;
	}

	public void setBoxSn(String boxSn) {
		this.boxSn = boxSn;
	}

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public String getProjectId() {
		return this.projectId;
	}

	public void setProjectId(String projectId) {
		this.projectId = projectId;
	}

	public String getProSn() {
		return this.proSn;
	}

	public void setProSn(String proSn) {
		this.proSn = proSn;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}

	public String getItemCode() {
		return this.itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public BigDecimal getItemSum() {
		return this.itemSum;
	}

	public void setItemSum(BigDecimal itemSum) {
		this.itemSum = itemSum;
	}

	public String getPrintUser() {
		return this.printUser;
	}

	public void setPrintUser(String printUser) {
		this.printUser = printUser;
	}

	public Date getPrintTime() {
		return this.printTime;
	}

	public void setPrintTime(Date printTime) {
		this.printTime = printTime;
	}

	public String getReprintUser() {
		return this.reprintUser;
	}

	public void setReprintUser(String reprintUser) {
		this.reprintUser = reprintUser;
	}

	public Date getReprintTime() {
		return this.reprintTime;
	}

	public void setReprintTime(Date reprintTime) {
		this.reprintTime = reprintTime;
	}


}
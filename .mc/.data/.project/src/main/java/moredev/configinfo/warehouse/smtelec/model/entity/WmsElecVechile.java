package moredev.configinfo.warehouse.smtelec.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：仓库电子周转料车信息表模型
 * @author zxm
 * 2024-02-25
 */
@Table("T_WMS_ELEC_VECHILE")
@DataVersion
public class WmsElecVechile implements BaseDomain {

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
	* 购买时间
	*/
	@Column(name = "BUYING_DATE")
	@JsonProperty("buyingDate")
	private Date buyingDate;
	/**
	* 使用部门
	*/
	@Column(name = "USE__DEPT")
	@JsonProperty("useDept")
	private String useDept;
	/**
	* 责任人
	*/
	@Column(name = "EMP_NO")
	@JsonProperty("empNo")
	private String empNo;
	/**
	* 备注
	*/
	@Column(name = "DEMO")
	@JsonProperty("demo")
	private String demo;
	/**
	* 料车SN
	*/
	@Column(name = "SKIP_SN")
	@JsonProperty("skipSn")
	private String skipSn;
	/**
	* 状态
	*/
	@Column(name = "STATUS")
	@JsonProperty("status")
	private String status;
	/**
	* 料车名称
	*/
	@Column(name = "SKIP_NAME")
	@JsonProperty("skipName")
	private String skipName;
	/**
	* 服务IP
	*/
	@Column(name = "SHELF_IP")
	@JsonProperty("shelfIp")
	private String shelfIp;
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

	public Date getBuyingDate() {
		return this.buyingDate;
	}

	public void setBuyingDate(Date buyingDate) {
		this.buyingDate = buyingDate;
	}

	public String getUseDept() {
		return this.useDept;
	}

	public void setUseDept(String useDept) {
		this.useDept = useDept;
	}

	public String getEmpNo() {
		return this.empNo;
	}

	public void setEmpNo(String empNo) {
		this.empNo = empNo;
	}

	public String getDemo() {
		return this.demo;
	}

	public void setDemo(String demo) {
		this.demo = demo;
	}

	public String getSkipSn() {
		return this.skipSn;
	}

	public void setSkipSn(String skipSn) {
		this.skipSn = skipSn;
	}

	public String getStatus() {
		return this.status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getSkipName() {
		return this.skipName;
	}

	public void setSkipName(String skipName) {
		this.skipName = skipName;
	}

	public String getShelfIp() {
		return this.shelfIp;
	}

	public void setShelfIp(String shelfIp) {
		this.shelfIp = shelfIp;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}
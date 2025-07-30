package moredev.suhclass.gatherinfo.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：临时包装生产打袋包信息表模型
 * @author suh
 * 2025-01-15
 */
@Table("T_SUH_PACK_PRINT_INFO")
@DataVersion
public class SuhPackPrintInfo implements BaseDomain {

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
	* 箱包ID
	*/
	@Column(name = "PACK_ID")
	@JsonProperty("packId")
	private String packId;
	/**
	* 袋包SN
	*/
	@Column(name = "BAG_SN")
	@JsonProperty("bagSn")
	private String bagSn;
	/**
	* 袋包数量
	*/
	@Column(name = "BAG_NUM")
	@JsonProperty("bagNum")
	private BigDecimal bagNum;
	/**
	* 产品ID
	*/
	@Column(name = "MDOEL_CODE_ID")
	@JsonProperty("mdoelCodeId")
	private String mdoelCodeId;
	/**
	* 袋包重量
	*/
	@Column(name = "BAG_WEIGHT")
	@JsonProperty("bagWeight")
	private String bagWeight;
	/**
	* 袋包计划数量
	*/
	@Column(name = "BAG_PLAN_NUM")
	@JsonProperty("bagPlanNum")
	private BigDecimal bagPlanNum;
	/**
	* 袋包状态
	*/
	@Column(name = "BAG_STATUS")
	@JsonProperty("bagStatus")
	private String bagStatus;
	/**
	* 是否打印
	*/
	@Column(name = "IS_PRINT", defaultValue = "N")
	@JsonProperty("isPrint")
	private String isPrint;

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

	public String getPackId() {
		return this.packId;
	}

	public void setPackId(String packId) {
		this.packId = packId;
	}

	public String getBagSn() {
		return this.bagSn;
	}

	public void setBagSn(String bagSn) {
		this.bagSn = bagSn;
	}

	public BigDecimal getBagNum() {
		return this.bagNum;
	}

	public void setBagNum(BigDecimal bagNum) {
		this.bagNum = bagNum;
	}

	public String getMdoelCodeId() {
		return this.mdoelCodeId;
	}

	public void setMdoelCodeId(String mdoelCodeId) {
		this.mdoelCodeId = mdoelCodeId;
	}

	public String getBagWeight() {
		return this.bagWeight;
	}

	public void setBagWeight(String bagWeight) {
		this.bagWeight = bagWeight;
	}

	public BigDecimal getBagPlanNum() {
		return this.bagPlanNum;
	}

	public void setBagPlanNum(BigDecimal bagPlanNum) {
		this.bagPlanNum = bagPlanNum;
	}

	public String getBagStatus() {
		return this.bagStatus;
	}

	public void setBagStatus(String bagStatus) {
		this.bagStatus = bagStatus;
	}

	public String getIsPrint() {
		return this.isPrint;
	}

	public void setIsPrint(String isPrint) {
		this.isPrint = isPrint;
	}


}
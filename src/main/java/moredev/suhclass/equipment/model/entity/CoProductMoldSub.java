package moredev.suhclass.equipment.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：产品摸具明细表模型
 * @author suh
 * 2025-05-28
 */
@Table("T_CO_PRODUCT_MOLD_SUB")
@DataVersion
public class CoProductMoldSub implements BaseDomain {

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
	* 主表ID
	*/
	@Column(name = "PM_ID")
	@JsonProperty("pmId")
	private String pmId;
	/**
	* 模具料号ID
	*/
	@Column(name = "MOLD_ITEM_CODE_ID")
	@JsonProperty("moldItemCodeId")
	private String moldItemCodeId;
	/**
	* 模具料号
	*/
	@Column(name = "MOLD_ITEM_CODE")
	@JsonProperty("moldItemCode")
	private String moldItemCode;
	/**
	* 压铸次数
	*/
	@Column(name = "DIECASTING_NUM")
	@JsonProperty("diecastingNum")
	private BigDecimal diecastingNum;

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

	public String getPmId() {
		return this.pmId;
	}

	public void setPmId(String pmId) {
		this.pmId = pmId;
	}

	public String getMoldItemCodeId() {
		return this.moldItemCodeId;
	}

	public void setMoldItemCodeId(String moldItemCodeId) {
		this.moldItemCodeId = moldItemCodeId;
	}

	public String getMoldItemCode() {
		return this.moldItemCode;
	}

	public void setMoldItemCode(String moldItemCode) {
		this.moldItemCode = moldItemCode;
	}

	public BigDecimal getDiecastingNum() {
		return this.diecastingNum;
	}

	public void setDiecastingNum(BigDecimal diecastingNum) {
		this.diecastingNum = diecastingNum;
	}


}
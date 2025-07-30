package moredev.configinfo.warehouse.smtelec.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：仓库电子周转料车灯编码模型
 * @author wzy
 * 2024-02-25
 */
@Table("T_WMS_ELEC_VECHILE_LAMP")
@DataVersion
public class WmsElecVechileLamp implements BaseDomain {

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
	* 货位编码
	*/
	@Column(name = "STORAGE_SN")
	@JsonProperty("storageSn")
	private String storageSn;
	/**
	* 灯硬体编码
	*/
	@Column(name = "SHELF_SN")
	@JsonProperty("shelfSn")
	private String shelfSn;
	/**
	* 是否亮灯
	*/
	@Column(name = "IS_LIGHT")
	@JsonProperty("isLight")
	private String isLight;
	/**
	* 是否多灯
	*/
	@Column(name = "IS_MULTI_LAMP")
	@JsonProperty("isMultiLamp")
	private String isMultiLamp;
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

	public String getStorageSn() {
		return this.storageSn;
	}

	public void setStorageSn(String storageSn) {
		this.storageSn = storageSn;
	}

	public String getShelfSn() {
		return this.shelfSn;
	}

	public void setShelfSn(String shelfSn) {
		this.shelfSn = shelfSn;
	}

	public String getIsLight() {
		return this.isLight;
	}

	public void setIsLight(String isLight) {
		this.isLight = isLight;
	}

	public String getIsMultiLamp() {
		return this.isMultiLamp;
	}

	public void setIsMultiLamp(String isMultiLamp) {
		this.isMultiLamp = isMultiLamp;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}
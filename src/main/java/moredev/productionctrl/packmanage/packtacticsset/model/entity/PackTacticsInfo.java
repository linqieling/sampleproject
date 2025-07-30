package moredev.productionctrl.packmanage.packtacticsset.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：包装策略主表模型
 * @author yuqian
 * 2024-02-25
 */
@Table("T_PACK_TACTICS_INFO")
@DataVersion
public class PackTacticsInfo implements BaseDomain {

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
	* 备注
	*/
	@Column(name = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* 混单包装
	*/
	@Column(name = "MIX_PACK")
	@JsonProperty("mixPack")
	private String mixPack;
	/**
	* 状态
	*/
	@Column(name = "STATUS", defaultValue = "Y")
	@JsonProperty("status")
	private String status;
	/**
	* 策略编码
	*/
	@Column(name = "TACTICS_CODE")
	@JsonProperty("tacticsCode")
	private String tacticsCode;
	/**
	* 策略名称
	*/
	@Column(name = "TACTICS_NAME")
	@JsonProperty("tacticsName")
	private String tacticsName;
	/**
	* 重量偏差
	*/
	@Column(name = "WEIGH_OFFSET")
	@JsonProperty("weighOffset")
	private BigDecimal weighOffset;
	/**
	* 称重方式
	*/
	@Column(name = "WEIGH_WAY")
	@JsonProperty("weighWay")
	private String weighWay;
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

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public String getMixPack() {
		return this.mixPack;
	}

	public void setMixPack(String mixPack) {
		this.mixPack = mixPack;
	}

	public String getStatus() {
		return this.status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getTacticsCode() {
		return this.tacticsCode;
	}

	public void setTacticsCode(String tacticsCode) {
		this.tacticsCode = tacticsCode;
	}

	public String getTacticsName() {
		return this.tacticsName;
	}

	public void setTacticsName(String tacticsName) {
		this.tacticsName = tacticsName;
	}

	public BigDecimal getWeighOffset() {
		return this.weighOffset;
	}

	public void setWeighOffset(BigDecimal weighOffset) {
		this.weighOffset = weighOffset;
	}

	public String getWeighWay() {
		return this.weighWay;
	}

	public void setWeighWay(String weighWay) {
		this.weighWay = weighWay;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}
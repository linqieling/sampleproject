package moredev.productionctrl.feederinfo.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import java.util.Date;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
 * 描述：FEEDER保养信息虚拟表模型
 * @author lj
 * 2024-05-29
 */
@BussVirtualTable
@DataVersion
public class ViewFeederMaintainInfo {

	/**
	* 单位名称
	*/
	@BussVirtualColumn(alias = "DATA_AUTH_NAME")
	@JsonProperty("dataAuthName")
	private String dataAuthName;
	/**
	* 主键
	*/
	@BussVirtualColumn(alias = "ID")
	@JsonProperty("id")
	private String id;
	/**
	* 创建人名称
	*/
	@BussVirtualColumn(alias = "CREATE_NAME")
	@JsonProperty("createName")
	private String createName;
	/**
	* 修改人名称
	*/
	@BussVirtualColumn(alias = "EDIT_NAME")
	@JsonProperty("editName")
	private String editName;
	/**
	* 组织机构
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* FEEDER SN
	*/
	@BussVirtualColumn(alias = "FEEDER_SN")
	@JsonProperty("feederSn")
	private String feederSn;
	/**
	* 状态值
	*/
	@BussVirtualColumn(alias = "STATUS")
	@JsonProperty("status")
	private String status;
	/**
	* FEEDER ID
	*/
	@BussVirtualColumn(alias = "FEEDER_ID")
	@JsonProperty("feederId")
	private String feederId;
	/**
	* FEEDER规格
	*/
	@BussVirtualColumn(alias = "FEEDER_SPEC")
	@JsonProperty("feederSpec")
	private String feederSpec;
	/**
	* FEEDER规格编码
	*/
	@BussVirtualColumn(alias = "FEEDER_SPEC_VALUE")
	@JsonProperty("feederSpecValue")
	private String feederSpecValue;
	/**
	* FEEDER类型
	*/
	@BussVirtualColumn(alias = "FEEDER_TYPE")
	@JsonProperty("feederType")
	private String feederType;
	/**
	* FEEDER类型编码
	*/
	@BussVirtualColumn(alias = "FEEDER_TYPE_KEY")
	@JsonProperty("feederTypeKey")
	private String feederTypeKey;
	/**
	* 创建人ID
	*/
	@BussVirtualColumn(alias = "CREATE_USER")
	@JsonProperty("createUser")
	private String createUser;
	/**
	* 创建时间
	*/
	@BussVirtualColumn(alias = "CREATE_TIME")
	@JsonProperty("createTime")
	private Date createTime;
	/**
	* 修改人ID
	*/
	@BussVirtualColumn(alias = "EDIT_USER")
	@JsonProperty("editUser")
	private String editUser;
	/**
	* 修改时间
	*/
	@BussVirtualColumn(alias = "EDIT_TIME")
	@JsonProperty("editTime")
	private Date editTime;
	/**
	* 当前使用点数
	*/
	@BussVirtualColumn(alias = "CURRENT_USE_QTY")
	@JsonProperty("currentUseQty")
	private BigDecimal currentUseQty;
	/**
	* 状态
	*/
	@BussVirtualColumn(alias = "STATUS_VALUE")
	@JsonProperty("statusValue")
	private String statusValue;
	/**
	* 保养状态
	*/
	@BussVirtualColumn(alias = "MAINTAIN_STATUS")
	@JsonProperty("maintainStatus")
	private String maintainStatus;

	public String getDataAuthName() {
		return this.dataAuthName;
	}

	public void setDataAuthName(String dataAuthName) {
		this.dataAuthName = dataAuthName;
	}

	public String getId() {
		return this.id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getCreateName() {
		return this.createName;
	}

	public void setCreateName(String createName) {
		this.createName = createName;
	}

	public String getEditName() {
		return this.editName;
	}

	public void setEditName(String editName) {
		this.editName = editName;
	}

	public String getDataAuth() {
		return this.dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public String getFeederSn() {
		return this.feederSn;
	}

	public void setFeederSn(String feederSn) {
		this.feederSn = feederSn;
	}

	public String getStatus() {
		return this.status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getFeederId() {
		return this.feederId;
	}

	public void setFeederId(String feederId) {
		this.feederId = feederId;
	}

	public String getFeederSpec() {
		return this.feederSpec;
	}

	public void setFeederSpec(String feederSpec) {
		this.feederSpec = feederSpec;
	}

	public String getFeederSpecValue() {
		return this.feederSpecValue;
	}

	public void setFeederSpecValue(String feederSpecValue) {
		this.feederSpecValue = feederSpecValue;
	}

	public String getFeederType() {
		return this.feederType;
	}

	public void setFeederType(String feederType) {
		this.feederType = feederType;
	}

	public String getFeederTypeKey() {
		return this.feederTypeKey;
	}

	public void setFeederTypeKey(String feederTypeKey) {
		this.feederTypeKey = feederTypeKey;
	}

	public String getCreateUser() {
		return this.createUser;
	}

	public void setCreateUser(String createUser) {
		this.createUser = createUser;
	}

	public Date getCreateTime() {
		return this.createTime;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	public String getEditUser() {
		return this.editUser;
	}

	public void setEditUser(String editUser) {
		this.editUser = editUser;
	}

	public Date getEditTime() {
		return this.editTime;
	}

	public void setEditTime(Date editTime) {
		this.editTime = editTime;
	}

	public BigDecimal getCurrentUseQty() {
		return this.currentUseQty;
	}

	public void setCurrentUseQty(BigDecimal currentUseQty) {
		this.currentUseQty = currentUseQty;
	}

	public String getStatusValue() {
		return this.statusValue;
	}

	public void setStatusValue(String statusValue) {
		this.statusValue = statusValue;
	}

	public String getMaintainStatus() {
		return this.maintainStatus;
	}

	public void setMaintainStatus(String maintainStatus) {
		this.maintainStatus = maintainStatus;
	}


}
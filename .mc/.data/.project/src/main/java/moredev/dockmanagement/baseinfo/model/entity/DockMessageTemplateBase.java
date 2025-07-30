package moredev.dockmanagement.baseinfo.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：小程序推送消息模板主表模型
 * @author hqj
 * 2023-12-22
 */
@Table("T_DOCK_MESSAGE_TEMPLATE_BASE")
@DataVersion
public class DockMessageTemplateBase implements BaseDomain {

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
	* 微信小程序模板ID
	*/
	@Column(name = "APP_TEMPLATE_ID")
	@JsonProperty("appTemplateId")
	private String appTemplateId;
	/**
	* 微信小程序模板标题
	*/
	@Column(name = "APP_TEMPLATE_TITLE")
	@JsonProperty("appTemplateTitle")
	private String appTemplateTitle;
	/**
	* 微信小程序模板类型
	*/
	@Column(name = "APP_TEMPLATE_TYPE")
	@JsonProperty("appTemplateType")
	private String appTemplateType;
	/**
	* 微信模板内容
	*/
	@Column(name = "APP_TEMPLATE_CONTENT")
	@JsonProperty("appTemplateContent")
	private String appTemplateContent;
	/**
	* 推送节点
	*/
	@Column(name = "PUSH_NODE")
	@JsonProperty("pushNode")
	private String pushNode;
	/**
	* 小程序内部提醒模板内容
	*/
	@Column(name = "TEMPLATE_CONTENT")
	@JsonProperty("templateContent")
	private String templateContent;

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

	public String getAppTemplateId() {
		return this.appTemplateId;
	}

	public void setAppTemplateId(String appTemplateId) {
		this.appTemplateId = appTemplateId;
	}

	public String getAppTemplateTitle() {
		return this.appTemplateTitle;
	}

	public void setAppTemplateTitle(String appTemplateTitle) {
		this.appTemplateTitle = appTemplateTitle;
	}

	public String getAppTemplateType() {
		return this.appTemplateType;
	}

	public void setAppTemplateType(String appTemplateType) {
		this.appTemplateType = appTemplateType;
	}

	public String getAppTemplateContent() {
		return this.appTemplateContent;
	}

	public void setAppTemplateContent(String appTemplateContent) {
		this.appTemplateContent = appTemplateContent;
	}

	public String getPushNode() {
		return this.pushNode;
	}

	public void setPushNode(String pushNode) {
		this.pushNode = pushNode;
	}

	public String getTemplateContent() {
		return this.templateContent;
	}

	public void setTemplateContent(String templateContent) {
		this.templateContent = templateContent;
	}


}
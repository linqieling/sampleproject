package moredev.dockmanagement.business.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：月台消息通知列表模型
 * @author hqj
 * 2024-01-03
 */
@Table("T_DOCK_MESSAGE")
@DataVersion
public class DockMessage implements BaseDomain {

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
	* 是否已读
	*/
	@Column(name = "IS_READ", defaultValue = "N")
	@JsonProperty("isRead")
	private String isRead;
	/**
	* 消息发送JSON
	*/
	@Column(name = "MSG_REQUEST_JSON")
	@JsonProperty("msgRequestJson")
	private String msgRequestJson;
	/**
	* 响应消息JSON信息
	*/
	@Column(name = "MSG_RESPONSE_JSON")
	@JsonProperty("msgResponseJson")
	private String msgResponseJson;
	/**
	* 预约单ID
	*/
	@Column(name = "APPOINT_ID")
	@JsonProperty("appointId")
	private String appointId;
	/**
	* 消息内容
	*/
	@Column(name = "CONTENT")
	@JsonProperty("content")
	private String content;
	/**
	* 微信UNION_ID
	*/
	@Column(name = "UNION_ID")
	@JsonProperty("unionId")
	private String unionId;
	/**
	* 微信OPENID
	*/
	@Column(name = "OPEN_ID")
	@JsonProperty("openId")
	private String openId;
	/**
	* 预约人姓名
	*/
	@Column(name = "APPOINT_PEOPLE")
	@JsonProperty("appointPeople")
	private String appointPeople;
	/**
	* 标题
	*/
	@Column(name = "TITLE")
	@JsonProperty("title")
	private String title;
	/**
	* 推送节点
	*/
	@Column(name = "PUSH_NODE")
	@JsonProperty("pushNode")
	private String pushNode;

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

	public String getIsRead() {
		return this.isRead;
	}

	public void setIsRead(String isRead) {
		this.isRead = isRead;
	}

	public String getMsgRequestJson() {
		return this.msgRequestJson;
	}

	public void setMsgRequestJson(String msgRequestJson) {
		this.msgRequestJson = msgRequestJson;
	}

	public String getMsgResponseJson() {
		return this.msgResponseJson;
	}

	public void setMsgResponseJson(String msgResponseJson) {
		this.msgResponseJson = msgResponseJson;
	}

	public String getAppointId() {
		return this.appointId;
	}

	public void setAppointId(String appointId) {
		this.appointId = appointId;
	}

	public String getContent() {
		return this.content;
	}

	public void setContent(String content) {
		this.content = content;
	}

	public String getUnionId() {
		return this.unionId;
	}

	public void setUnionId(String unionId) {
		this.unionId = unionId;
	}

	public String getOpenId() {
		return this.openId;
	}

	public void setOpenId(String openId) {
		this.openId = openId;
	}

	public String getAppointPeople() {
		return this.appointPeople;
	}

	public void setAppointPeople(String appointPeople) {
		this.appointPeople = appointPeople;
	}

	public String getTitle() {
		return this.title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getPushNode() {
		return this.pushNode;
	}

	public void setPushNode(String pushNode) {
		this.pushNode = pushNode;
	}


}
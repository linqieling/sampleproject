package moredev.dockmanagement.baseinfo.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：小程序推送消息模板详情表模型
 * @author hqj
 * 2023-12-22
 */
@Table("T_DOCK_MESSAGE_TEMPLATE_DETAIL")
@DataVersion
public class DockMessageTemplateDetail implements BaseDomain {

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
	* 模板主表ID
	*/
	@Column(name = "TEMPLATE_BASE_ID")
	@JsonProperty("templateBaseId")
	private String templateBaseId;
	/**
	* 模板值
	*/
	@Column(name = "TEMPLATE_KEY")
	@JsonProperty("templateKey")
	private String templateKey;
	/**
	* 模板表字段值
	*/
	@Column(name = "TEMPLATE_VAL")
	@JsonProperty("templateVal")
	private String templateVal;
	/**
	* 模板值转换类型
	*/
	@Column(name = "TEMPLATE_VAL_TYPE")
	@JsonProperty("templateValType")
	private String templateValType;
	/**
	* 模板值转换代码全路径
	*/
	@Column(name = "TEMPLATE_TRAN_CODE")
	@JsonProperty("templateTranCode")
	private String templateTranCode;
	/**
	* 模板值类型(1:微信/2:小程序内部)
	*/
	@Column(name = "KET_TYPE")
	@JsonProperty("ketType")
	private String ketType;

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

	public String getTemplateBaseId() {
		return this.templateBaseId;
	}

	public void setTemplateBaseId(String templateBaseId) {
		this.templateBaseId = templateBaseId;
	}

	public String getTemplateKey() {
		return this.templateKey;
	}

	public void setTemplateKey(String templateKey) {
		this.templateKey = templateKey;
	}

	public String getTemplateVal() {
		return this.templateVal;
	}

	public void setTemplateVal(String templateVal) {
		this.templateVal = templateVal;
	}

	public String getTemplateValType() {
		return this.templateValType;
	}

	public void setTemplateValType(String templateValType) {
		this.templateValType = templateValType;
	}

	public String getTemplateTranCode() {
		return this.templateTranCode;
	}

	public void setTemplateTranCode(String templateTranCode) {
		this.templateTranCode = templateTranCode;
	}

	public String getKetType() {
		return this.ketType;
	}

	public void setKetType(String ketType) {
		this.ketType = ketType;
	}


}
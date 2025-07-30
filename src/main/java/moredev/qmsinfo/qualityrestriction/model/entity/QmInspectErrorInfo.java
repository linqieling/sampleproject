package moredev.qmsinfo.qualityrestriction.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
 * 描述：PM_检验单不良处理信息模型
 * @author chs
 * 2024-02-25
 */
@Table("T_QM_INSPECT_ERROR_INFO")
@DataVersion
public class QmInspectErrorInfo implements BaseDomain {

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
	* 处理方式 数据字典 QM_HANDLE
	*/
	@Column(name = "HANDLE")
	@JsonProperty("handle")
	private String handle;
	/**
	* 处理时间
	*/
	@Column(name = "HANDLE_TIME")
	@JsonProperty("handleTime")
	private Date handleTime;
	/**
	* 处理人
	*/
	@Column(name = "HANDLE_USER")
	@JsonProperty("handleUser")
	private String handleUser;
	/**
	* 物料 产品SN
	*/
	@Column(name = "ITEM_SN")
	@JsonProperty("itemSn")
	private String itemSn;
	/**
	* 备注
	*/
	@Column(name = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* 替换SN
	*/
	@Column(name = "REPLACE_SN")
	@JsonProperty("replaceSn")
	private String replaceSn;
	/**
	* 检测阶别
	*/
	@Column(name = "TEST_STEP")
	@JsonProperty("testStep")
	private String testStep;
	/**
	* 不良代码
	*/
	@BussVirtualColumn(alias = "T2ERROR_CODE")
	@JsonProperty("t2errorCode")
	private String t2errorCode;
	/**
	* 检验结果ID
	*/
	@BussVirtualColumn(alias = "T2ID")
	@JsonProperty("t2id")
	private String t2id;
	/**
	* 检验项目
	*/
	@BussVirtualColumn(alias = "T2TEST_ITEM_NAME")
	@JsonProperty("t2testItemName")
	private String t2testItemName;
	/**
	* 缺陷等级
	*/
	@BussVirtualColumn(alias = "T3ERROR_LEVEL")
	@JsonProperty("t3errorLevel")
	private String t3errorLevel;
	/**
	* 不良名称
	*/
	@BussVirtualColumn(alias = "T3ERROR_NAME")
	@JsonProperty("t3errorName")
	private String t3errorName;
	/**
	* 处理登录名
	*/
	@BussVirtualColumn(alias = "T4LOGIN_NAME")
	@JsonProperty("t4loginName")
	private String t4loginName;
	/**
	* 检验项目类型
	*/
	@BussVirtualColumn(alias = "T5VALUE")
	@JsonProperty("t5value")
	private String t5value;
	/**
	* 检验结果
	*/
	@BussVirtualColumn(alias = "T6VALUE")
	@JsonProperty("t6value")
	private String t6value;
	/**
	* 物料ID
	*/
	@Column(name = "ITEM_CODE_ID")
	@JsonProperty("itemCodeId")
	private String itemCodeId;
	/**
	* 检验单ID
	*/
	@Column(name = "DOC_ID")
	@JsonProperty("docId")
	private String docId;
	/**
	* 物料料号
	*/
	@Column(name = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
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

	public String getHandle() {
		return this.handle;
	}

	public void setHandle(String handle) {
		this.handle = handle;
	}

	public Date getHandleTime() {
		return this.handleTime;
	}

	public void setHandleTime(Date handleTime) {
		this.handleTime = handleTime;
	}

	public String getHandleUser() {
		return this.handleUser;
	}

	public void setHandleUser(String handleUser) {
		this.handleUser = handleUser;
	}

	public String getItemSn() {
		return this.itemSn;
	}

	public void setItemSn(String itemSn) {
		this.itemSn = itemSn;
	}

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public String getReplaceSn() {
		return this.replaceSn;
	}

	public void setReplaceSn(String replaceSn) {
		this.replaceSn = replaceSn;
	}

	public String getTestStep() {
		return this.testStep;
	}

	public void setTestStep(String testStep) {
		this.testStep = testStep;
	}

	public String getT2errorCode() {
		return this.t2errorCode;
	}

	public void setT2errorCode(String t2errorCode) {
		this.t2errorCode = t2errorCode;
	}

	public String getT2id() {
		return this.t2id;
	}

	public void setT2id(String t2id) {
		this.t2id = t2id;
	}

	public String getT2testItemName() {
		return this.t2testItemName;
	}

	public void setT2testItemName(String t2testItemName) {
		this.t2testItemName = t2testItemName;
	}

	public String getT3errorLevel() {
		return this.t3errorLevel;
	}

	public void setT3errorLevel(String t3errorLevel) {
		this.t3errorLevel = t3errorLevel;
	}

	public String getT3errorName() {
		return this.t3errorName;
	}

	public void setT3errorName(String t3errorName) {
		this.t3errorName = t3errorName;
	}

	public String getT4loginName() {
		return this.t4loginName;
	}

	public void setT4loginName(String t4loginName) {
		this.t4loginName = t4loginName;
	}

	public String getT5value() {
		return this.t5value;
	}

	public void setT5value(String t5value) {
		this.t5value = t5value;
	}

	public String getT6value() {
		return this.t6value;
	}

	public void setT6value(String t6value) {
		this.t6value = t6value;
	}

	public String getItemCodeId() {
		return this.itemCodeId;
	}

	public void setItemCodeId(String itemCodeId) {
		this.itemCodeId = itemCodeId;
	}

	public String getDocId() {
		return this.docId;
	}

	public void setDocId(String docId) {
		this.docId = docId;
	}

	public String getItemCode() {
		return this.itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}
package com.more.buss.db.barcodeconfigura;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：条码生成配置明细模型
 * @author wzy
 * 2024-02-25
 */
@Table("T_CO_SN_CONFIGURE_DETAIL")
@DataVersion
public class CoSnConfigureDetail implements BaseDomain {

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
	* 码段  数据字典CODE_SEGMENT  1、数据源  2、文本  3、日期变量
	*/
	@Column(name = "CODE_SEGMENT")
	@JsonProperty("codeSegment")
	private String codeSegment;
	/**
	* 条码配置ID
	*/
	@Column(name = "CONFIGURE_ID")
	@JsonProperty("configureId")
	private String configureId;
	/**
	* 配置顺序
	*/
	@Column(name = "CONFIGURE_SEQ")
	@JsonProperty("configureSeq")
	private BigDecimal configureSeq;
	/**
	* 数据源配置类型
	*/
	@Column(name = "CONFIGURE_TYPE")
	@JsonProperty("configureType")
	private String configureType;
	/**
	* 数据源配置内容
	*/
	@Column(name = "CONFIGURE_VAL")
	@JsonProperty("configureVal")
	private String configureVal;
	/**
	* 填充字符
	*/
	@Column(name = "FILL_CHAR")
	@JsonProperty("fillChar")
	private String fillChar;
	/**
	* 填充方式  数据字典FILL_TYPE  1、无填充  2、左填充  3、右填充
	*/
	@Column(name = "FILL_TYPE")
	@JsonProperty("fillType")
	private String fillType;
	/**
	* 长度
	*/
	@Column(name = "ITEM_LEN")
	@JsonProperty("itemLen")
	private BigDecimal itemLen;
	/**
	* 值域
	*/
	@Column(name = "ITEM_VALUE")
	@JsonProperty("itemValue")
	private String itemValue;
	/**
	* 起始流水号
	*/
	@Column(name = "START_NUM")
	@JsonProperty("startNum")
	private String startNum;
	/**
	* 流水号计算
	*/
	@Column(name = "START_RESET")
	@JsonProperty("startReset")
	private String startReset;
	/**
	* 唯一性管控-实体
	*/
	@Column(name = "IS_CONTROL")
	@JsonProperty("isControl")
	private String isControl;
	/**
	* 最大长度
	*/
	@Column(name = "MAX_ITEM_LEN")
	@JsonProperty("maxItemLen")
	private BigDecimal maxItemLen;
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

	public String getCodeSegment() {
		return this.codeSegment;
	}

	public void setCodeSegment(String codeSegment) {
		this.codeSegment = codeSegment;
	}

	public String getConfigureId() {
		return this.configureId;
	}

	public void setConfigureId(String configureId) {
		this.configureId = configureId;
	}

	public BigDecimal getConfigureSeq() {
		return this.configureSeq;
	}

	public void setConfigureSeq(BigDecimal configureSeq) {
		this.configureSeq = configureSeq;
	}

	public String getConfigureType() {
		return this.configureType;
	}

	public void setConfigureType(String configureType) {
		this.configureType = configureType;
	}

	public String getConfigureVal() {
		return this.configureVal;
	}

	public void setConfigureVal(String configureVal) {
		this.configureVal = configureVal;
	}

	public String getFillChar() {
		return this.fillChar;
	}

	public void setFillChar(String fillChar) {
		this.fillChar = fillChar;
	}

	public String getFillType() {
		return this.fillType;
	}

	public void setFillType(String fillType) {
		this.fillType = fillType;
	}

	public BigDecimal getItemLen() {
		return this.itemLen;
	}

	public void setItemLen(BigDecimal itemLen) {
		this.itemLen = itemLen;
	}

	public String getItemValue() {
		return this.itemValue;
	}

	public void setItemValue(String itemValue) {
		this.itemValue = itemValue;
	}

	public String getStartNum() {
		return this.startNum;
	}

	public void setStartNum(String startNum) {
		this.startNum = startNum;
	}

	public String getStartReset() {
		return this.startReset;
	}

	public void setStartReset(String startReset) {
		this.startReset = startReset;
	}

	public String getIsControl() {
		return this.isControl;
	}

	public void setIsControl(String isControl) {
		this.isControl = isControl;
	}

	public BigDecimal getMaxItemLen() {
		return this.maxItemLen;
	}

	public void setMaxItemLen(BigDecimal maxItemLen) {
		this.maxItemLen = maxItemLen;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}
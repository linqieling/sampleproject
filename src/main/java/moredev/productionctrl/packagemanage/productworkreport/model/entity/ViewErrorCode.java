package moredev.productionctrl.packagemanage.productworkreport.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：不良代码虚拟表模型
* @author cjf
* 2023-06-19
*/
@BussVirtualTable
@DataVersion
public class ViewErrorCode   {

	/**
	* 组织机构
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* MKEY
	*/
	@BussVirtualColumn(alias = "MKEY")
	@JsonProperty("mkey")
	private String mkey;
	/**
	* 不良代码
	*/
	@BussVirtualColumn(alias = "VAL")
	@JsonProperty("val")
	private String val;
	/**
	* 创建人
	*/
	@BussVirtualColumn(alias = "CREATE_USER")
	@JsonProperty("createUser")
	private String createUser;
	/**
	* 创建部门
	*/
	@BussVirtualColumn(alias = "DEPT_ID")
	@JsonProperty("deptId")
	private String deptId;
	/**
	* 不良名称
	*/
	@BussVirtualColumn(alias = "ERROR_NAME")
	@JsonProperty("errorName")
	private String errorName;
	/**
	* 不良类型值
	*/
	@BussVirtualColumn(alias = "ERROR_TYPE")
	@JsonProperty("errorType")
	private String errorType;
	/**
	* 不良分类值
	*/
	@BussVirtualColumn(alias = "ERROR_CLASS")
	@JsonProperty("errorClass")
	private String errorClass;
	/**
	* 不良描述
	*/
	@BussVirtualColumn(alias = "ERROR_DESC")
	@JsonProperty("errorDesc")
	private String errorDesc;
	/**
	* 不良等级
	*/
	@BussVirtualColumn(alias = "ERROR_LEVEL")
	@JsonProperty("errorLevel")
	private String errorLevel;
	/**
	* 不良类型
	*/
	@BussVirtualColumn(alias = "ERROR_TYPE_NAME")
	@JsonProperty("errorTypeName")
	private String errorTypeName;
	/**
	* 不良分类
	*/
	@BussVirtualColumn(alias = "ERROR_CLASS_NAME")
	@JsonProperty("errorClassName")
	private String errorClassName;

	public String getDataAuth() {
		return this.dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public String getMkey() {
		return this.mkey;
	}

	public void setMkey(String mkey) {
		this.mkey = mkey;
	}

	public String getVal() {
		return this.val;
	}

	public void setVal(String val) {
		this.val = val;
	}

	public String getCreateUser() {
		return this.createUser;
	}

	public void setCreateUser(String createUser) {
		this.createUser = createUser;
	}

	public String getDeptId() {
		return this.deptId;
	}

	public void setDeptId(String deptId) {
		this.deptId = deptId;
	}

	public String getErrorName() {
		return this.errorName;
	}

	public void setErrorName(String errorName) {
		this.errorName = errorName;
	}

	public String getErrorType() {
		return this.errorType;
	}

	public void setErrorType(String errorType) {
		this.errorType = errorType;
	}

	public String getErrorClass() {
		return this.errorClass;
	}

	public void setErrorClass(String errorClass) {
		this.errorClass = errorClass;
	}

	public String getErrorDesc() {
		return this.errorDesc;
	}

	public void setErrorDesc(String errorDesc) {
		this.errorDesc = errorDesc;
	}

	public String getErrorLevel() {
		return this.errorLevel;
	}

	public void setErrorLevel(String errorLevel) {
		this.errorLevel = errorLevel;
	}

	public String getErrorTypeName() {
		return this.errorTypeName;
	}

	public void setErrorTypeName(String errorTypeName) {
		this.errorTypeName = errorTypeName;
	}

	public String getErrorClassName() {
		return this.errorClassName;
	}

	public void setErrorClassName(String errorClassName) {
		this.errorClassName = errorClassName;
	}


}
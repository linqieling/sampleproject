package moredev.qmsinfo.qualityrestriction.model.form;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;

import com.more.fw.api.orm.annotation.BussVirtualColumn;
import moredev.qmsinfo.qualityrestriction.model.entity.QmInspectParentInfo;

/**
* 描述：PM_检验母本信息模型
* @author wx
* 2022-11-25
*/
@Table("T_QM_INSPECT_PARENT_INFO")
public class QmInspectParentInfo20221103150636  extends QmInspectParentInfo   {

	/**
	* RETURNUSER
	*/
	@BussVirtualColumn(alias = "RETURNUSER")
	@JsonProperty("returnuser")
	private java.lang.Object returnuser;
	/**
	* TESTNAME
	*/
	@BussVirtualColumn(alias = "TESTNAME")
	@JsonProperty("testname")
	private java.lang.Object testname;
	/**
	* EDITNAME
	*/
	@BussVirtualColumn(alias = "EDITNAME")
	@JsonProperty("editname")
	private java.lang.Object editname;
	/**
	* SAMPLINGUSER
	*/
	@BussVirtualColumn(alias = "SAMPLINGUSER")
	@JsonProperty("samplinguser")
	private java.lang.Object samplinguser;
	/**
	* deptname
	*/
	@BussVirtualColumn(alias = "deptname")
	@JsonProperty("deptname")
	private java.lang.Object deptname;

	public java.lang.Object getReturnuser() {
		return this.returnuser;
	}

	public void setReturnuser(java.lang.Object returnuser) {
		this.returnuser = returnuser;
	}

	public java.lang.Object getTestname() {
		return this.testname;
	}

	public void setTestname(java.lang.Object testname) {
		this.testname = testname;
	}

	public java.lang.Object getEditname() {
		return this.editname;
	}

	public void setEditname(java.lang.Object editname) {
		this.editname = editname;
	}

	public java.lang.Object getSamplinguser() {
		return this.samplinguser;
	}

	public void setSamplinguser(java.lang.Object samplinguser) {
		this.samplinguser = samplinguser;
	}

	public java.lang.Object getDeptname() {
		return this.deptname;
	}

	public void setDeptname(java.lang.Object deptname) {
		this.deptname = deptname;
	}


}
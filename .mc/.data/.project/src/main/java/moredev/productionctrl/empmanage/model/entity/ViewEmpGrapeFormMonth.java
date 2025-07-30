package moredev.productionctrl.empmanage.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
 * 描述：员工葡萄图考核按月统计分数模型
 * @author lj
 * 2024-08-20
 */
@BussVirtualTable
@DataVersion
public class ViewEmpGrapeFormMonth {

	/**
	* 当月分数
	*/
	@BussVirtualColumn(alias = "MONTH_SCORE_VAL")
	@JsonProperty("monthScoreVal")
	private BigDecimal monthScoreVal;
	/**
	* 考核月份
	*/
	@BussVirtualColumn(alias = "ASSESS_MONTH_VAL")
	@JsonProperty("assessMonthVal")
	private String assessMonthVal;
	/**
	* 部门
	*/
	@BussVirtualColumn(alias = "DEPART_VAL")
	@JsonProperty("departVal")
	private String departVal;
	/**
	* 人员ID
	*/
	@BussVirtualColumn(alias = "EMP_ID")
	@JsonProperty("empId")
	private String empId;
	/**
	* 人员姓名
	*/
	@BussVirtualColumn(alias = "PERSON_VAL")
	@JsonProperty("personVal")
	private String personVal;
	/**
	* 部门ID
	*/
	@BussVirtualColumn(alias = "DEPT_ID")
	@JsonProperty("deptId")
	private String deptId;
	/**
	* 创建人
	*/
	@BussVirtualColumn(alias = "CREATE_USER")
	@JsonProperty("createUser")
	private String createUser;
	/**
	* 组织机构
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* 组织机构名称
	*/
	@BussVirtualColumn(alias = "DATA_AUTH_NAME")
	@JsonProperty("dataAuthName")
	private String dataAuthName;

	public BigDecimal getMonthScoreVal() {
		return this.monthScoreVal;
	}

	public void setMonthScoreVal(BigDecimal monthScoreVal) {
		this.monthScoreVal = monthScoreVal;
	}

	public String getAssessMonthVal() {
		return this.assessMonthVal;
	}

	public void setAssessMonthVal(String assessMonthVal) {
		this.assessMonthVal = assessMonthVal;
	}

	public String getDepartVal() {
		return this.departVal;
	}

	public void setDepartVal(String departVal) {
		this.departVal = departVal;
	}

	public String getEmpId() {
		return this.empId;
	}

	public void setEmpId(String empId) {
		this.empId = empId;
	}

	public String getPersonVal() {
		return this.personVal;
	}

	public void setPersonVal(String personVal) {
		this.personVal = personVal;
	}

	public String getDeptId() {
		return this.deptId;
	}

	public void setDeptId(String deptId) {
		this.deptId = deptId;
	}

	public String getCreateUser() {
		return this.createUser;
	}

	public void setCreateUser(String createUser) {
		this.createUser = createUser;
	}

	public String getDataAuth() {
		return this.dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public String getDataAuthName() {
		return this.dataAuthName;
	}

	public void setDataAuthName(String dataAuthName) {
		this.dataAuthName = dataAuthName;
	}


}
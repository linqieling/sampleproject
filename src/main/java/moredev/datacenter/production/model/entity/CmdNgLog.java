package moredev.datacenter.production.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import java.util.Date;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：PM_作业错误日志模型
* @author wzy
* 2023-09-08
*/
@BussVirtualTable
@DataVersion
public class CmdNgLog   {

	/**
	* 主键
	*/
	@BussVirtualColumn(alias = "ID")
	@JsonProperty("id")
	private String id;
	/**
	* 组织机构
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* 创建人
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
	* 操作时间
	*/
	@BussVirtualColumn(alias = "EXEC_TIME")
	@JsonProperty("execTime")
	private Date execTime;
	/**
	* 指令编码
	*/
	@BussVirtualColumn(alias = "CMD_CODE")
	@JsonProperty("cmdCode")
	private String cmdCode;
	/**
	* 存储过程编码
	*/
	@BussVirtualColumn(alias = "PROC_CODE")
	@JsonProperty("procCode")
	private String procCode;
	/**
	* AREA_SN
	*/
	@BussVirtualColumn(alias = "AREA_SN")
	@JsonProperty("areaSn")
	private String areaSn;
	/**
	* WORKSTATION_SN
	*/
	@BussVirtualColumn(alias = "WORKSTATION_SN")
	@JsonProperty("workstationSn")
	private String workstationSn;
	/**
	* WH_CODE
	*/
	@BussVirtualColumn(alias = "WH_CODE")
	@JsonProperty("whCode")
	private String whCode;
	/**
	* 单据号
	*/
	@BussVirtualColumn(alias = "DOC_NO")
	@JsonProperty("docNo")
	private String docNo;
	/**
	* EMP_NO
	*/
	@BussVirtualColumn(alias = "EMP_NO")
	@JsonProperty("empNo")
	private String empNo;
	/**
	* RESULT_STATUS
	*/
	@BussVirtualColumn(alias = "RESULT_STATUS")
	@JsonProperty("resultStatus")
	private BigDecimal resultStatus;
	/**
	* 处理结果
	*/
	@BussVirtualColumn(alias = "CMD_RES")
	@JsonProperty("cmdRes")
	private String cmdRes;
	/**
	* 客户端ip
	*/
	@BussVirtualColumn(alias = "DEVICE_IP")
	@JsonProperty("deviceIp")
	private String deviceIp;
	/**
	* 服务端ip
	*/
	@BussVirtualColumn(alias = "SERVER_IP")
	@JsonProperty("serverIp")
	private String serverIp;
	/**
	* 组织机构名称
	*/
	@BussVirtualColumn(alias = "DATA_AUTH_NAME")
	@JsonProperty("dataAuthName")
	private String dataAuthName;
	/**
	* 指令名称
	*/
	@BussVirtualColumn(alias = "TCL_NAME")
	@JsonProperty("tclName")
	private String tclName;
	/**
	* 线别
	*/
	@BussVirtualColumn(alias = "AREA_NAME")
	@JsonProperty("areaName")
	private String areaName;
	/**
	* 工作中心
	*/
	@BussVirtualColumn(alias = "WORKSTATION_NAME")
	@JsonProperty("workstationName")
	private String workstationName;
	/**
	* 仓库
	*/
	@BussVirtualColumn(alias = "WH_NAME")
	@JsonProperty("whName")
	private String whName;
	/**
	* 操作人
	*/
	@BussVirtualColumn(alias = "EMP_NAME")
	@JsonProperty("empName")
	private String empName;

	public String getId() {
		return this.id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getDataAuth() {
		return this.dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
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

	public Date getExecTime() {
		return this.execTime;
	}

	public void setExecTime(Date execTime) {
		this.execTime = execTime;
	}

	public String getCmdCode() {
		return this.cmdCode;
	}

	public void setCmdCode(String cmdCode) {
		this.cmdCode = cmdCode;
	}

	public String getProcCode() {
		return this.procCode;
	}

	public void setProcCode(String procCode) {
		this.procCode = procCode;
	}

	public String getAreaSn() {
		return this.areaSn;
	}

	public void setAreaSn(String areaSn) {
		this.areaSn = areaSn;
	}

	public String getWorkstationSn() {
		return this.workstationSn;
	}

	public void setWorkstationSn(String workstationSn) {
		this.workstationSn = workstationSn;
	}

	public String getWhCode() {
		return this.whCode;
	}

	public void setWhCode(String whCode) {
		this.whCode = whCode;
	}

	public String getDocNo() {
		return this.docNo;
	}

	public void setDocNo(String docNo) {
		this.docNo = docNo;
	}

	public String getEmpNo() {
		return this.empNo;
	}

	public void setEmpNo(String empNo) {
		this.empNo = empNo;
	}

	public BigDecimal getResultStatus() {
		return this.resultStatus;
	}

	public void setResultStatus(BigDecimal resultStatus) {
		this.resultStatus = resultStatus;
	}

	public String getCmdRes() {
		return this.cmdRes;
	}

	public void setCmdRes(String cmdRes) {
		this.cmdRes = cmdRes;
	}

	public String getDeviceIp() {
		return this.deviceIp;
	}

	public void setDeviceIp(String deviceIp) {
		this.deviceIp = deviceIp;
	}

	public String getServerIp() {
		return this.serverIp;
	}

	public void setServerIp(String serverIp) {
		this.serverIp = serverIp;
	}

	public String getDataAuthName() {
		return this.dataAuthName;
	}

	public void setDataAuthName(String dataAuthName) {
		this.dataAuthName = dataAuthName;
	}

	public String getTclName() {
		return this.tclName;
	}

	public void setTclName(String tclName) {
		this.tclName = tclName;
	}

	public String getAreaName() {
		return this.areaName;
	}

	public void setAreaName(String areaName) {
		this.areaName = areaName;
	}

	public String getWorkstationName() {
		return this.workstationName;
	}

	public void setWorkstationName(String workstationName) {
		this.workstationName = workstationName;
	}

	public String getWhName() {
		return this.whName;
	}

	public void setWhName(String whName) {
		this.whName = whName;
	}

	public String getEmpName() {
		return this.empName;
	}

	public void setEmpName(String empName) {
		this.empName = empName;
	}


}
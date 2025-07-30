package moredev.defaultmodule.util.tableoperateloger.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：页面导出任务进度N2产品表模型
 * @author lgh
 * 2024-02-25
 */
@Table("T_EXPORT_TASK_PROGRESS")
@DataVersion
public class ExportTaskProgress implements BaseDomain {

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
	* 页面标识
	*/
	@Column(name = "PAGE_ID")
	@JsonProperty("pageId")
	private String pageId;
	/**
	* 任务数
	*/
	@Column(name = "TASK_QTY")
	@JsonProperty("taskQty")
	private BigDecimal taskQty;
	/**
	* 当前任务
	*/
	@Column(name = "CUR_TASK_QTY")
	@JsonProperty("curTaskQty")
	private BigDecimal curTaskQty;
	/**
	* 当前进度
	*/
	@Column(name = "CUR_TASK_PROGRESS")
	@JsonProperty("curTaskProgress")
	private BigDecimal curTaskProgress;
	/**
	* 任务状态  0  未开始  1进行中  2已完成  3  取消
	*/
	@Column(name = "TASK_STATE")
	@JsonProperty("taskState")
	private String taskState;
	/**
	* 总任务进度
	*/
	@Column(name = "TOTAL_TASK_PROGRESS")
	@JsonProperty("totalTaskProgress")
	private BigDecimal totalTaskProgress;
	/**
	* 文件路径
	*/
	@Column(name = "FILE_PATH")
	@JsonProperty("filePath")
	private String filePath;
	/**
	* 导出的参数
	*/
	@Column(name = "PARAM")
	@JsonProperty("param")
	private String param;
	/**
	* 文件的大小B
	*/
	@Column(name = "FILE_SIZE")
	@JsonProperty("fileSize")
	private BigDecimal fileSize;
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

	public String getPageId() {
		return this.pageId;
	}

	public void setPageId(String pageId) {
		this.pageId = pageId;
	}

	public BigDecimal getTaskQty() {
		return this.taskQty;
	}

	public void setTaskQty(BigDecimal taskQty) {
		this.taskQty = taskQty;
	}

	public BigDecimal getCurTaskQty() {
		return this.curTaskQty;
	}

	public void setCurTaskQty(BigDecimal curTaskQty) {
		this.curTaskQty = curTaskQty;
	}

	public BigDecimal getCurTaskProgress() {
		return this.curTaskProgress;
	}

	public void setCurTaskProgress(BigDecimal curTaskProgress) {
		this.curTaskProgress = curTaskProgress;
	}

	public String getTaskState() {
		return this.taskState;
	}

	public void setTaskState(String taskState) {
		this.taskState = taskState;
	}

	public BigDecimal getTotalTaskProgress() {
		return this.totalTaskProgress;
	}

	public void setTotalTaskProgress(BigDecimal totalTaskProgress) {
		this.totalTaskProgress = totalTaskProgress;
	}

	public String getFilePath() {
		return this.filePath;
	}

	public void setFilePath(String filePath) {
		this.filePath = filePath;
	}

	public String getParam() {
		return this.param;
	}

	public void setParam(String param) {
		this.param = param;
	}

	public BigDecimal getFileSize() {
		return this.fileSize;
	}

	public void setFileSize(BigDecimal fileSize) {
		this.fileSize = fileSize;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}
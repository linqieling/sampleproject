package moredev.agv.agvtask.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：AGV任务列表模型
 * @author hqj
 * 2024-02-25
 */
@Table("T_AGV_TASK_LIST")
@DataVersion
public class AgvTaskList implements BaseDomain {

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
	* 任务编号
	*/
	@Column(name = "TASK_CODE")
	@JsonProperty("taskCode")
	private String taskCode;
	/**
	* 请求ID
	*/
	@Column(name = "REQUEST_ID")
	@JsonProperty("requestId")
	private String requestId;
	/**
	* 单据编号
	*/
	@Column(name = "DOC_NUM")
	@JsonProperty("docNum")
	private String docNum;
	/**
	* 起点
	*/
	@Column(name = "FROM_POINT")
	@JsonProperty("fromPoint")
	private String fromPoint;
	/**
	* 终点
	*/
	@Column(name = "TO_POINT")
	@JsonProperty("toPoint")
	private String toPoint;
	/**
	* 物料条码
	*/
	@Column(name = "ITEM_SN")
	@JsonProperty("itemSn")
	private String itemSn;
	/**
	* 容器类型
	*/
	@Column(name = "TYPE")
	@JsonProperty("type")
	private String type;
	/**
	* 优先级
	*/
	@Column(name = "PRIORITY")
	@JsonProperty("priority")
	private String priority;
	/**
	* 同组编号
	*/
	@Column(name = "GROUP_ID")
	@JsonProperty("groupId")
	private String groupId;
	/**
	* 操作类型
	*/
	@Column(name = "DIRECTION")
	@JsonProperty("direction")
	private String direction;
	/**
	* 配送结果
	*/
	@Column(name = "RESULT")
	@JsonProperty("result")
	private String result;
	/**
	* 返回消息
	*/
	@Column(name = "MSG")
	@JsonProperty("msg")
	private String msg;
	/**
	* 开始时间
	*/
	@Column(name = "START_TIME")
	@JsonProperty("startTime")
	private Date startTime;
	/**
	* 消耗时长
	*/
	@Column(name = "CONSUME_TIME")
	@JsonProperty("consumeTime")
	private Date consumeTime;
	/**
	* 执行状态
	*/
	@Column(name = "EXECUTE_STATUS")
	@JsonProperty("executeStatus")
	private String executeStatus;
	/**
	* 结束时间
	*/
	@Column(name = "END_TIME")
	@JsonProperty("endTime")
	private Date endTime;
	/**
	* 任务类型
	*/
	@Column(name = "TASK_TYPE")
	@JsonProperty("taskType")
	private String taskType;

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

	public String getTaskCode() {
		return this.taskCode;
	}

	public void setTaskCode(String taskCode) {
		this.taskCode = taskCode;
	}

	public String getRequestId() {
		return this.requestId;
	}

	public void setRequestId(String requestId) {
		this.requestId = requestId;
	}

	public String getDocNum() {
		return this.docNum;
	}

	public void setDocNum(String docNum) {
		this.docNum = docNum;
	}

	public String getFromPoint() {
		return this.fromPoint;
	}

	public void setFromPoint(String fromPoint) {
		this.fromPoint = fromPoint;
	}

	public String getToPoint() {
		return this.toPoint;
	}

	public void setToPoint(String toPoint) {
		this.toPoint = toPoint;
	}

	public String getItemSn() {
		return this.itemSn;
	}

	public void setItemSn(String itemSn) {
		this.itemSn = itemSn;
	}

	public String getType() {
		return this.type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public String getPriority() {
		return this.priority;
	}

	public void setPriority(String priority) {
		this.priority = priority;
	}

	public String getGroupId() {
		return this.groupId;
	}

	public void setGroupId(String groupId) {
		this.groupId = groupId;
	}

	public String getDirection() {
		return this.direction;
	}

	public void setDirection(String direction) {
		this.direction = direction;
	}

	public String getResult() {
		return this.result;
	}

	public void setResult(String result) {
		this.result = result;
	}

	public String getMsg() {
		return this.msg;
	}

	public void setMsg(String msg) {
		this.msg = msg;
	}

	public Date getStartTime() {
		return this.startTime;
	}

	public void setStartTime(Date startTime) {
		this.startTime = startTime;
	}

	public Date getConsumeTime() {
		return this.consumeTime;
	}

	public void setConsumeTime(Date consumeTime) {
		this.consumeTime = consumeTime;
	}

	public String getExecuteStatus() {
		return this.executeStatus;
	}

	public void setExecuteStatus(String executeStatus) {
		this.executeStatus = executeStatus;
	}

	public Date getEndTime() {
		return this.endTime;
	}

	public void setEndTime(Date endTime) {
		this.endTime = endTime;
	}

	public String getTaskType() {
		return this.taskType;
	}

	public void setTaskType(String taskType) {
		this.taskType = taskType;
	}


}
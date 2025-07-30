package moredev.productionctrl.technologymanagement.esopmanage.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：PM_ESOP信息操作记录表模型
 * @author lj
 * 2024-06-18
 */
@Table("T_CO_ESOP_INFO_LOG")
@DataVersion
public class CoEsopInfoLog implements BaseDomain {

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
	* 操作T_CO_ESOP_FILE_MODEL_INFO_SUB的ID
	*/
	@Column(name = "ESOP_FILE_MODEL_IFNO_SUB")
	@JsonProperty("esopFileModelIfnoSub")
	private String esopFileModelIfnoSub;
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
	* 文件编码
	*/
	@Column(name = "FILE_CODE")
	@JsonProperty("fileCode")
	private String fileCode;
	/**
	* 文件名称
	*/
	@Column(name = "FILE_NAME")
	@JsonProperty("fileName")
	private String fileName;
	/**
	* 文件路径
	*/
	@Column(name = "FILE_PATH")
	@JsonProperty("filePath")
	private String filePath;
	/**
	* 文件版本
	*/
	@Column(name = "FILE_VER")
	@JsonProperty("fileVer")
	private String fileVer;
	/**
	* 生产阶别
	*/
	@Column(name = "PRODUCT_STEP")
	@JsonProperty("productStep")
	private String productStep;
	/**
	* 加工面
	*/
	@Column(name = "PRODUCT_SIDE")
	@JsonProperty("productSide")
	private String productSide;
	/**
	* 是否默认
	*/
	@Column(name = "IS_DETAULT")
	@JsonProperty("isDetault")
	private String isDetault;
	/**
	* 是否有效
	*/
	@Column(name = "IS_VALID")
	@JsonProperty("isValid")
	private String isValid;
	/**
	* 操作类型
	*/
	@Column(name = "OPERATE_TYPE")
	@JsonProperty("operateType")
	private String operateType;
	/**
	* 操作时间
	*/
	@Column(name = "OPERATE_DATE")
	@JsonProperty("operateDate")
	private Date operateDate;
	/**
	* 备注
	*/
	@Column(name = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* 工序号
	*/
	@Column(name = "GROUP_ID")
	@JsonProperty("groupId")
	private String groupId;
	/**
	* 产品料号
	*/
	@Column(name = "MODEL_CODE")
	@JsonProperty("modelCode")
	private String modelCode;
	/**
	* 产品版本
	*/
	@Column(name = "MODEL_VER")
	@JsonProperty("modelVer")
	private String modelVer;
	/**
	* 操作T_CO_ESOP_INFO的ID
	*/
	@Column(name = "ESOP_INFO_ID")
	@JsonProperty("esopInfoId")
	private String esopInfoId;
	/**
	* 操作T_CO_ESOP_MODEL_INFO的ID
	*/
	@Column(name = "ESOP_MODEL_INFO_ID")
	@JsonProperty("esopModelInfoId")
	private String esopModelInfoId;
	/**
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION", defaultValue = "0")
	@JsonProperty("dataVersion")
	private Long dataVersion;
	/**
	* ESOP文件信息ID
	*/
	@Column(name = "ESOP_FILE_ID")
	@JsonProperty("esopFileId")
	private String esopFileId;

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

	public String getEsopFileModelIfnoSub() {
		return this.esopFileModelIfnoSub;
	}

	public void setEsopFileModelIfnoSub(String esopFileModelIfnoSub) {
		this.esopFileModelIfnoSub = esopFileModelIfnoSub;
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

	public String getFileCode() {
		return this.fileCode;
	}

	public void setFileCode(String fileCode) {
		this.fileCode = fileCode;
	}

	public String getFileName() {
		return this.fileName;
	}

	public void setFileName(String fileName) {
		this.fileName = fileName;
	}

	public String getFilePath() {
		return this.filePath;
	}

	public void setFilePath(String filePath) {
		this.filePath = filePath;
	}

	public String getFileVer() {
		return this.fileVer;
	}

	public void setFileVer(String fileVer) {
		this.fileVer = fileVer;
	}

	public String getProductStep() {
		return this.productStep;
	}

	public void setProductStep(String productStep) {
		this.productStep = productStep;
	}

	public String getProductSide() {
		return this.productSide;
	}

	public void setProductSide(String productSide) {
		this.productSide = productSide;
	}

	public String getIsDetault() {
		return this.isDetault;
	}

	public void setIsDetault(String isDetault) {
		this.isDetault = isDetault;
	}

	public String getIsValid() {
		return this.isValid;
	}

	public void setIsValid(String isValid) {
		this.isValid = isValid;
	}

	public String getOperateType() {
		return this.operateType;
	}

	public void setOperateType(String operateType) {
		this.operateType = operateType;
	}

	public Date getOperateDate() {
		return this.operateDate;
	}

	public void setOperateDate(Date operateDate) {
		this.operateDate = operateDate;
	}

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public String getGroupId() {
		return this.groupId;
	}

	public void setGroupId(String groupId) {
		this.groupId = groupId;
	}

	public String getModelCode() {
		return this.modelCode;
	}

	public void setModelCode(String modelCode) {
		this.modelCode = modelCode;
	}

	public String getModelVer() {
		return this.modelVer;
	}

	public void setModelVer(String modelVer) {
		this.modelVer = modelVer;
	}

	public String getEsopInfoId() {
		return this.esopInfoId;
	}

	public void setEsopInfoId(String esopInfoId) {
		this.esopInfoId = esopInfoId;
	}

	public String getEsopModelInfoId() {
		return this.esopModelInfoId;
	}

	public void setEsopModelInfoId(String esopModelInfoId) {
		this.esopModelInfoId = esopModelInfoId;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}

	public String getEsopFileId() {
		return this.esopFileId;
	}

	public void setEsopFileId(String esopFileId) {
		this.esopFileId = esopFileId;
	}


}
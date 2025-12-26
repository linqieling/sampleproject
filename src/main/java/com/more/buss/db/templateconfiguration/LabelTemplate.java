package com.more.buss.db.templateconfiguration;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：标签模板信息模型
 * @author diguang.li
 * 2025-12-24
 */
@Table("T_CO_LABEL_TEMPLATE")
@DataVersion
public class LabelTemplate implements BaseDomain {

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
	* 模板名称
	*/
	@Column(name = "LABEL_NAME")
	@JsonProperty("labelName")
	private String labelName;
	/**
	* 模板状态
	*/
	@Column(name = "STATUS")
	@JsonProperty("status")
	private String status;
	/**
	* 样例图  路径
	*/
	@Column(name = "SAMPLE_MAP")
	@JsonProperty("sampleMap")
	private String sampleMap;
	/**
	* 模板文件  路径
	*/
	@Column(name = "MODEL_FILE")
	@JsonProperty("modelFile")
	private String modelFile;
	/**
	* 共享标识
	*/
	@Column(name = "SHARE_SIGN")
	@JsonProperty("shareSign")
	private String shareSign;
	/**
	* 打印份数
	*/
	@Column(name = "PRINT_NUM")
	@JsonProperty("printNum")
	private BigDecimal printNum;
	/**
	* 样例图  原始文件名
	*/
	@Column(name = "SAMPLE_MAP_S")
	@JsonProperty("sampleMapS")
	private String sampleMapS;
	/**
	* 模板文件  原始文件名
	*/
	@Column(name = "MODEL_FILE_S")
	@JsonProperty("modelFileS")
	private String modelFileS;
	/**
	* 纸张长
	*/
	@Column(name = "LABEL_LENGTH")
	@JsonProperty("labelLength")
	private BigDecimal labelLength;
	/**
	* 纸张宽
	*/
	@Column(name = "LABEL_WIDTH")
	@JsonProperty("labelWidth")
	private BigDecimal labelWidth;
	/**
	* 尺寸单位
	*/
	@Column(name = "SIZE_UNIT")
	@JsonProperty("sizeUnit")
	private String sizeUnit;
	/**
	* 标签样式
	*/
	@Column(name = "LABELCSS")
	@JsonProperty("labelcss")
	private String labelcss;
	/**
	* 外箱标签标识
	*/
	@Column(name = "BOX_LABEL_FLAG")
	@JsonProperty("boxLabelFlag")
	private String boxLabelFlag;
	/**
	* 允许重打
	*/
	@Column(name = "ALLOW_REPRINT")
	@JsonProperty("allowReprint")
	private String allowReprint;
	/**
	* 模板类型
	*/
	@Column(name = "LABEL_TYPE", defaultValue = "0")
	@JsonProperty("labelType")
	private String labelType;
	/**
	* 模板MD5值
	*/
	@Column(name = "LABEL_MD5")
	@JsonProperty("labelMd5")
	private String labelMd5;
	/**
	* 是否同步云标签
	*/
	@Column(name = "SYNC_FLAG", defaultValue = "1")
	@JsonProperty("syncFlag")
	private String syncFlag;
	/**
	* 同步时间
	*/
	@Column(name = "SYNC_TIME")
	@JsonProperty("syncTime")
	private Date syncTime;
	/**
	* 模板分类
	*/
	@Column(name = "LABEL_SORT")
	@JsonProperty("labelSort")
	private String labelSort;
	/**
	* 是否清单
	*/
	@Column(name = "DOC_FLAG")
	@JsonProperty("docFlag")
	private String docFlag;
	/**
	* 标签行
	*/
	@Column(name = "LABEL_ROW")
	@JsonProperty("labelRow")
	private BigDecimal labelRow;
	/**
	* 标签列
	*/
	@Column(name = "LABEL_COL")
	@JsonProperty("labelCol")
	private BigDecimal labelCol;
	/**
	* 水平间距
	*/
	@Column(name = "HORIZONTAL_SPACING")
	@JsonProperty("horizontalSpacing")
	private BigDecimal horizontalSpacing;
	/**
	* 垂直间距
	*/
	@Column(name = "VERTICAL_SPACING")
	@JsonProperty("verticalSpacing")
	private BigDecimal verticalSpacing;
	/**
	* 标签长
	*/
	@Column(name = "L_LENGTH")
	@JsonProperty("lLength")
	private BigDecimal lLength;
	/**
	* 标签宽
	*/
	@Column(name = "L_WIDTH")
	@JsonProperty("lWidth")
	private BigDecimal lWidth;
	/**
	* 尺子宽距
	*/
	@Column(name = "RULERL_WIDTH")
	@JsonProperty("rulerlWidth")
	private BigDecimal rulerlWidth;
	/**
	* 供应链模板ID
	*/
	@Column(name = "SCM_ID")
	@JsonProperty("scmId")
	private String scmId;
	/**
	* 模板版本
	*/
	@Column(name = "LABEL_VERSION")
	@JsonProperty("labelVersion")
	private String labelVersion;
	/**
	* 旋转类型
	*/
	@Column(name = "ROTATE_TYPE")
	@JsonProperty("rotateType")
	private String rotateType;
	/**
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION", defaultValue = "0")
	@JsonProperty("dataVersion")
	private Long dataVersion;
	/**
	* 模板文件ID
	*/
	@Column(name = "MODEL_FILE_ID")
	@JsonProperty("modelFileId")
	private String modelFileId;
	/**
	* 对应批次标签ID（对标专用）
	*/
	@Column(name = "BATCH_TEMPLATE_ID")
	@JsonProperty("batchTemplateId")
	private String batchTemplateId;
	/**
	* 是否远峰：1远峰年周，2否，3远峰年月日
	*/
	@Column(name = "IS_YUANFENG", defaultValue = "2")
	@JsonProperty("isYuanfeng")
	private String isYuanfeng;
	/**
	* 责任角色
	*/
	@Column(name = "ROLE")
	@JsonProperty("role")
	private String role;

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

	public String getLabelName() {
		return this.labelName;
	}

	public void setLabelName(String labelName) {
		this.labelName = labelName;
	}

	public String getStatus() {
		return this.status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getSampleMap() {
		return this.sampleMap;
	}

	public void setSampleMap(String sampleMap) {
		this.sampleMap = sampleMap;
	}

	public String getModelFile() {
		return this.modelFile;
	}

	public void setModelFile(String modelFile) {
		this.modelFile = modelFile;
	}

	public String getShareSign() {
		return this.shareSign;
	}

	public void setShareSign(String shareSign) {
		this.shareSign = shareSign;
	}

	public BigDecimal getPrintNum() {
		return this.printNum;
	}

	public void setPrintNum(BigDecimal printNum) {
		this.printNum = printNum;
	}

	public String getSampleMapS() {
		return this.sampleMapS;
	}

	public void setSampleMapS(String sampleMapS) {
		this.sampleMapS = sampleMapS;
	}

	public String getModelFileS() {
		return this.modelFileS;
	}

	public void setModelFileS(String modelFileS) {
		this.modelFileS = modelFileS;
	}

	public BigDecimal getLabelLength() {
		return this.labelLength;
	}

	public void setLabelLength(BigDecimal labelLength) {
		this.labelLength = labelLength;
	}

	public BigDecimal getLabelWidth() {
		return this.labelWidth;
	}

	public void setLabelWidth(BigDecimal labelWidth) {
		this.labelWidth = labelWidth;
	}

	public String getSizeUnit() {
		return this.sizeUnit;
	}

	public void setSizeUnit(String sizeUnit) {
		this.sizeUnit = sizeUnit;
	}

	public String getLabelcss() {
		return this.labelcss;
	}

	public void setLabelcss(String labelcss) {
		this.labelcss = labelcss;
	}

	public String getBoxLabelFlag() {
		return this.boxLabelFlag;
	}

	public void setBoxLabelFlag(String boxLabelFlag) {
		this.boxLabelFlag = boxLabelFlag;
	}

	public String getAllowReprint() {
		return this.allowReprint;
	}

	public void setAllowReprint(String allowReprint) {
		this.allowReprint = allowReprint;
	}

	public String getLabelType() {
		return this.labelType;
	}

	public void setLabelType(String labelType) {
		this.labelType = labelType;
	}

	public String getLabelMd5() {
		return this.labelMd5;
	}

	public void setLabelMd5(String labelMd5) {
		this.labelMd5 = labelMd5;
	}

	public String getSyncFlag() {
		return this.syncFlag;
	}

	public void setSyncFlag(String syncFlag) {
		this.syncFlag = syncFlag;
	}

	public Date getSyncTime() {
		return this.syncTime;
	}

	public void setSyncTime(Date syncTime) {
		this.syncTime = syncTime;
	}

	public String getLabelSort() {
		return this.labelSort;
	}

	public void setLabelSort(String labelSort) {
		this.labelSort = labelSort;
	}

	public String getDocFlag() {
		return this.docFlag;
	}

	public void setDocFlag(String docFlag) {
		this.docFlag = docFlag;
	}

	public BigDecimal getLabelRow() {
		return this.labelRow;
	}

	public void setLabelRow(BigDecimal labelRow) {
		this.labelRow = labelRow;
	}

	public BigDecimal getLabelCol() {
		return this.labelCol;
	}

	public void setLabelCol(BigDecimal labelCol) {
		this.labelCol = labelCol;
	}

	public BigDecimal getHorizontalSpacing() {
		return this.horizontalSpacing;
	}

	public void setHorizontalSpacing(BigDecimal horizontalSpacing) {
		this.horizontalSpacing = horizontalSpacing;
	}

	public BigDecimal getVerticalSpacing() {
		return this.verticalSpacing;
	}

	public void setVerticalSpacing(BigDecimal verticalSpacing) {
		this.verticalSpacing = verticalSpacing;
	}

	public BigDecimal getLLength() {
		return this.lLength;
	}

	public void setLLength(BigDecimal lLength) {
		this.lLength = lLength;
	}

	public BigDecimal getLWidth() {
		return this.lWidth;
	}

	public void setLWidth(BigDecimal lWidth) {
		this.lWidth = lWidth;
	}

	public BigDecimal getRulerlWidth() {
		return this.rulerlWidth;
	}

	public void setRulerlWidth(BigDecimal rulerlWidth) {
		this.rulerlWidth = rulerlWidth;
	}

	public String getScmId() {
		return this.scmId;
	}

	public void setScmId(String scmId) {
		this.scmId = scmId;
	}

	public String getLabelVersion() {
		return this.labelVersion;
	}

	public void setLabelVersion(String labelVersion) {
		this.labelVersion = labelVersion;
	}

	public String getRotateType() {
		return this.rotateType;
	}

	public void setRotateType(String rotateType) {
		this.rotateType = rotateType;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}

	public String getModelFileId() {
		return this.modelFileId;
	}

	public void setModelFileId(String modelFileId) {
		this.modelFileId = modelFileId;
	}

	public String getBatchTemplateId() {
		return this.batchTemplateId;
	}

	public void setBatchTemplateId(String batchTemplateId) {
		this.batchTemplateId = batchTemplateId;
	}

	public String getIsYuanfeng() {
		return this.isYuanfeng;
	}

	public void setIsYuanfeng(String isYuanfeng) {
		this.isYuanfeng = isYuanfeng;
	}

	public String getRole() {
		return this.role;
	}

	public void setRole(String role) {
		this.role = role;
	}


}
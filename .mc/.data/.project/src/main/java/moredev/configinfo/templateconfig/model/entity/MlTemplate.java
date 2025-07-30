package moredev.configinfo.templateconfig.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：标签模板信息表模型
 * @author orcladmin
 * 2024-02-25
 */
@Table("ML_TEMPLATE")
@DataVersion
public class MlTemplate implements BaseDomain {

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
	* 编辑打印份数
	*/
	@Column(name = "ALLOW_EDIT_COPIES")
	@JsonProperty("allowEditCopies")
	private String allowEditCopies;
	/**
	* 允许重打
	*/
	@Column(name = "ALLOW_REPRINT")
	@JsonProperty("allowReprint")
	private String allowReprint;
	/**
	* 外箱标签标识
	*/
	@Column(name = "BOX_LABEL_FLAG")
	@JsonProperty("boxLabelFlag")
	private String boxLabelFlag;
	/**
	* 水平间距
	*/
	@Column(name = "HORIZONTAL_SPACING")
	@JsonProperty("horizontalSpacing")
	private BigDecimal horizontalSpacing;
	/**
	* 是否清单
	*/
	@Column(name = "IS_DOC_FLAG")
	@JsonProperty("isDocFlag")
	private String isDocFlag;
	/**
	* 是否同步云标签
	*/
	@Column(name = "IS_SYCN_FLAG")
	@JsonProperty("isSycnFlag")
	private String isSycnFlag;
	/**
	* 标签列
	*/
	@Column(name = "LABEL_COL")
	@JsonProperty("labelCol")
	private BigDecimal labelCol;
	/**
	* 纸张长
	*/
	@Column(name = "LABEL_LENGTH")
	@JsonProperty("labelLength")
	private BigDecimal labelLength;
	/**
	* 模板MD5值
	*/
	@Column(name = "LABEL_MD5")
	@JsonProperty("labelMd5")
	private String labelMd5;
	/**
	* 模板名称
	*/
	@Column(name = "LABEL_NAME")
	@JsonProperty("labelName")
	private String labelName;
	/**
	* 标签行
	*/
	@Column(name = "LABEL_ROW")
	@JsonProperty("labelRow")
	private BigDecimal labelRow;
	/**
	* 模板分类
	*/
	@Column(name = "LABEL_SORT")
	@JsonProperty("labelSort")
	private String labelSort;
	/**
	* 模板类型
	*/
	@Column(name = "LABEL_TYPE")
	@JsonProperty("labelType")
	private String labelType;
	/**
	* 模板版本
	*/
	@Column(name = "LABEL_VERSION")
	@JsonProperty("labelVersion")
	private String labelVersion;
	/**
	* 纸张宽
	*/
	@Column(name = "LABEL_WIDTH")
	@JsonProperty("labelWidth")
	private BigDecimal labelWidth;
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
	* 模板文件 路径
	*/
	@Column(name = "MODEL_FILE")
	@JsonProperty("modelFile")
	private String modelFile;
	/**
	* 模板文件 原始文件名
	*/
	@Column(name = "MODEL_FILE_S")
	@JsonProperty("modelFileS")
	private String modelFileS;
	/**
	* 打印份数
	*/
	@Column(name = "PRINT_NUM")
	@JsonProperty("printNum")
	private BigDecimal printNum;
	/**
	* 旋转类型
	*/
	@Column(name = "ROTATE_TYPE")
	@JsonProperty("rotateType")
	private String rotateType;
	/**
	* 尺子宽距
	*/
	@Column(name = "RULERL_WIDTH")
	@JsonProperty("rulerlWidth")
	private BigDecimal rulerlWidth;
	/**
	* 样例图 路径
	*/
	@Column(name = "SAMPLE_MAP")
	@JsonProperty("sampleMap")
	private String sampleMap;
	/**
	* 样例图 原始文件名
	*/
	@Column(name = "SAMPLE_MAP_S")
	@JsonProperty("sampleMapS")
	private String sampleMapS;
	/**
	* 供应链模板ID
	*/
	@Column(name = "SCM_ID")
	@JsonProperty("scmId")
	private String scmId;
	/**
	* 共享标识
	*/
	@Column(name = "SHARE_SIGN")
	@JsonProperty("shareSign")
	private String shareSign;
	/**
	* 尺寸单位
	*/
	@Column(name = "SIZE_UNIT")
	@JsonProperty("sizeUnit")
	private String sizeUnit;
	/**
	* 模板状态
	*/
	@Column(name = "STATUS")
	@JsonProperty("status")
	private String status;
	/**
	* 同步时间
	*/
	@Column(name = "SYNC_TIME")
	@JsonProperty("syncTime")
	private Date syncTime;
	/**
	* 垂直间距
	*/
	@Column(name = "VERTICAL_SPACING")
	@JsonProperty("verticalSpacing")
	private BigDecimal verticalSpacing;
	/**
	* 标签样式
	*/
	@Column(name = "LABELCSS")
	@JsonProperty("labelcss")
	private String labelcss;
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

	public String getAllowEditCopies() {
		return this.allowEditCopies;
	}

	public void setAllowEditCopies(String allowEditCopies) {
		this.allowEditCopies = allowEditCopies;
	}

	public String getAllowReprint() {
		return this.allowReprint;
	}

	public void setAllowReprint(String allowReprint) {
		this.allowReprint = allowReprint;
	}

	public String getBoxLabelFlag() {
		return this.boxLabelFlag;
	}

	public void setBoxLabelFlag(String boxLabelFlag) {
		this.boxLabelFlag = boxLabelFlag;
	}

	public BigDecimal getHorizontalSpacing() {
		return this.horizontalSpacing;
	}

	public void setHorizontalSpacing(BigDecimal horizontalSpacing) {
		this.horizontalSpacing = horizontalSpacing;
	}

	public String getIsDocFlag() {
		return this.isDocFlag;
	}

	public void setIsDocFlag(String isDocFlag) {
		this.isDocFlag = isDocFlag;
	}

	public String getIsSycnFlag() {
		return this.isSycnFlag;
	}

	public void setIsSycnFlag(String isSycnFlag) {
		this.isSycnFlag = isSycnFlag;
	}

	public BigDecimal getLabelCol() {
		return this.labelCol;
	}

	public void setLabelCol(BigDecimal labelCol) {
		this.labelCol = labelCol;
	}

	public BigDecimal getLabelLength() {
		return this.labelLength;
	}

	public void setLabelLength(BigDecimal labelLength) {
		this.labelLength = labelLength;
	}

	public String getLabelMd5() {
		return this.labelMd5;
	}

	public void setLabelMd5(String labelMd5) {
		this.labelMd5 = labelMd5;
	}

	public String getLabelName() {
		return this.labelName;
	}

	public void setLabelName(String labelName) {
		this.labelName = labelName;
	}

	public BigDecimal getLabelRow() {
		return this.labelRow;
	}

	public void setLabelRow(BigDecimal labelRow) {
		this.labelRow = labelRow;
	}

	public String getLabelSort() {
		return this.labelSort;
	}

	public void setLabelSort(String labelSort) {
		this.labelSort = labelSort;
	}

	public String getLabelType() {
		return this.labelType;
	}

	public void setLabelType(String labelType) {
		this.labelType = labelType;
	}

	public String getLabelVersion() {
		return this.labelVersion;
	}

	public void setLabelVersion(String labelVersion) {
		this.labelVersion = labelVersion;
	}

	public BigDecimal getLabelWidth() {
		return this.labelWidth;
	}

	public void setLabelWidth(BigDecimal labelWidth) {
		this.labelWidth = labelWidth;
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

	public String getModelFile() {
		return this.modelFile;
	}

	public void setModelFile(String modelFile) {
		this.modelFile = modelFile;
	}

	public String getModelFileS() {
		return this.modelFileS;
	}

	public void setModelFileS(String modelFileS) {
		this.modelFileS = modelFileS;
	}

	public BigDecimal getPrintNum() {
		return this.printNum;
	}

	public void setPrintNum(BigDecimal printNum) {
		this.printNum = printNum;
	}

	public String getRotateType() {
		return this.rotateType;
	}

	public void setRotateType(String rotateType) {
		this.rotateType = rotateType;
	}

	public BigDecimal getRulerlWidth() {
		return this.rulerlWidth;
	}

	public void setRulerlWidth(BigDecimal rulerlWidth) {
		this.rulerlWidth = rulerlWidth;
	}

	public String getSampleMap() {
		return this.sampleMap;
	}

	public void setSampleMap(String sampleMap) {
		this.sampleMap = sampleMap;
	}

	public String getSampleMapS() {
		return this.sampleMapS;
	}

	public void setSampleMapS(String sampleMapS) {
		this.sampleMapS = sampleMapS;
	}

	public String getScmId() {
		return this.scmId;
	}

	public void setScmId(String scmId) {
		this.scmId = scmId;
	}

	public String getShareSign() {
		return this.shareSign;
	}

	public void setShareSign(String shareSign) {
		this.shareSign = shareSign;
	}

	public String getSizeUnit() {
		return this.sizeUnit;
	}

	public void setSizeUnit(String sizeUnit) {
		this.sizeUnit = sizeUnit;
	}

	public String getStatus() {
		return this.status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public Date getSyncTime() {
		return this.syncTime;
	}

	public void setSyncTime(Date syncTime) {
		this.syncTime = syncTime;
	}

	public BigDecimal getVerticalSpacing() {
		return this.verticalSpacing;
	}

	public void setVerticalSpacing(BigDecimal verticalSpacing) {
		this.verticalSpacing = verticalSpacing;
	}

	public String getLabelcss() {
		return this.labelcss;
	}

	public void setLabelcss(String labelcss) {
		this.labelcss = labelcss;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}
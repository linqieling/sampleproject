package moredev.productionctrl.packmanage.packoperation.model.vo;

import java.io.Serializable;
import java.util.List;

/**
 * @Title 包装操作--容器信息数据展示
 * @Description 包装操作--容器信息数据展示
 * @ClassName PackContainerInfoVo
 * @Author yuqian
 * @Copyright: Copyright 2011-2023 morewis
 * @ChangeLog: 2022-5-24 yuqian 创建类
 */
public class PackContainerInfoTreeVo implements Serializable {
	private static final long serialVersionUID = 1L;
	
	/**
	 * @Description 组织机构
	 */
	private String name;
	
	/**
	 * @Description 包装SN
	 */
	private String containerSn;

	/**
	 * @Description 层级名称
	 */
	private String levelName;

	/**
	 * @Description 数量/容量
	 */
	private String packQty;

	/**
	 * @Description 状态
	 */
	private String shipmentFlag;

	/**
	 * @Description 层级
	 */
	private String packLevel;

	/**
	 * @Description 子集
	 */
	private List<PackContainerInfoTreeVo> children;
	
	/**
	 * @Description 组织机构Id
	 */
	private String dataAuth;
	
	/**
	 * @Description 上级容器sn
	 */
	private String parentSn;
	
	/**
	 * @Description id
	 */
	private String id;
	
	/**
	 * @Description 状态
	 */
	private String containerFlag;
	
	/**
	 * @Description 容量
	 */
	private String capacity;
	
	/**
	 * @Description 校验规则ID
	 */
	private String snCheckRule;
	
	/**
	 * @Description 标签模板
	 */
	private String labelId;
	
	/**
	 * @Description 生成规则ID
	 */
	private String snGenRule;
	
	/**
	 * @Description 标签打印
	 */
	private String printLabel;
	
	/**
	 * @Description 是否自动生成条码规则
	 */
	private String snGenRuleFlag;
	
	/**
	 * @Description 生成条码规则Id
	 */
	private String snGenRuleId;
	
	/**
	 * @Description 是否标签打印
	 */
	private String labelFlag;
	
	/**
	 * @Description 校验规则id
	 */
	private String snCheckRuleId;
	
	/**
	 * @Description 策略编码
	 */
	private String tacticsCode;
	
	/**
	 * @Description 标签模板
	 */
	private String labelName;

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getContainerSn() {
		return containerSn;
	}

	public void setContainerSn(String containerSn) {
		this.containerSn = containerSn;
	}

	public String getLevelName() {
		return levelName;
	}

	public void setLevelName(String levelName) {
		this.levelName = levelName;
	}

	public String getPackQty() {
		return packQty;
	}

	public void setPackQty(String packQty) {
		this.packQty = packQty;
	}

	public String getShipmentFlag() {
		return shipmentFlag;
	}

	public void setShipmentFlag(String shipmentFlag) {
		this.shipmentFlag = shipmentFlag;
	}

	public List<PackContainerInfoTreeVo> getChildren() {
		return children;
	}

	public void setChildren(List<PackContainerInfoTreeVo> children) {
		this.children = children;
	}

	public String getPackLevel() {
		return packLevel;
	}

	public void setPackLevel(String packLevel) {
		this.packLevel = packLevel;
	}

	public String getDataAuth() {
		return dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public String getParentSn() {
		return parentSn;
	}

	public void setParentSn(String parentSn) {
		this.parentSn = parentSn;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getContainerFlag() {
		return containerFlag;
	}

	public void setContainerFlag(String containerFlag) {
		this.containerFlag = containerFlag;
	}

	public String getCapacity() {
		return capacity;
	}

	public void setCapacity(String capacity) {
		this.capacity = capacity;
	}

	public String getSnCheckRule() {
		return snCheckRule;
	}

	public void setSnCheckRule(String snCheckRule) {
		this.snCheckRule = snCheckRule;
	}

	public String getLabelId() {
		return labelId;
	}

	public void setLabelId(String labelId) {
		this.labelId = labelId;
	}

	public String getSnGenRule() {
		return snGenRule;
	}

	public void setSnGenRule(String snGenRule) {
		this.snGenRule = snGenRule;
	}

	public String getPrintLabel() {
		return printLabel;
	}

	public void setPrintLabel(String printLabel) {
		this.printLabel = printLabel;
	}

	public String getSnGenRuleFlag() {
		return snGenRuleFlag;
	}

	public void setSnGenRuleFlag(String snGenRuleFlag) {
		this.snGenRuleFlag = snGenRuleFlag;
	}

	public String getSnGenRuleId() {
		return snGenRuleId;
	}

	public void setSnGenRuleId(String snGenRuleId) {
		this.snGenRuleId = snGenRuleId;
	}

	public String getLabelFlag() {
		return labelFlag;
	}

	public void setLabelFlag(String labelFlag) {
		this.labelFlag = labelFlag;
	}

	public String getSnCheckRuleId() {
		return snCheckRuleId;
	}

	public void setSnCheckRuleId(String snCheckRuleId) {
		this.snCheckRuleId = snCheckRuleId;
	}

	public String getTacticsCode() {
		return tacticsCode;
	}

	public void setTacticsCode(String tacticsCode) {
		this.tacticsCode = tacticsCode;
	}

	public String getLabelName() {
		return labelName;
	}

	public void setLabelName(String labelName) {
		this.labelName = labelName;
	}
	
}
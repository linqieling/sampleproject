package moredev.productionctrl.packmanage.packtacticsset.model.vo;

import moredev.productionctrl.packmanage.packtacticsset.model.entity.PackTacticsDetail;

/**
 * 
 * @ClassName: PackTacticsDetailVo
 * @Description: 包装层级信息
 * @author wangxiang
 * @date 2023-02-27 15:48:56
 */
public class PackTacticsDetailVo extends PackTacticsDetail {
	

	/**
	 * 标签模板名称
	 */
	private String labelName;
	
	/**
	 * 标签生成规则名称
	 */
	private String snGenRuleName;
	
	
	/**
	 * 条码校验规则名称
	 */
	private String snCheckRuleName;
	
	
	/**
	 * @Description 是否标签打印
	 */
	private String labelFlag;
	
	/**
	 * @Description 是否自动生成条码规则
	 */
	private String snGenRuleFlag;
	


	public String getLabelFlag() {
		return labelFlag;
	}


	public void setLabelFlag(String labelFlag) {
		this.labelFlag = labelFlag;
	}


	public String getSnGenRuleFlag() {
		return snGenRuleFlag;
	}


	public void setSnGenRuleFlag(String snGenRuleFlag) {
		this.snGenRuleFlag = snGenRuleFlag;
	}


	public String getLabelName() {
		return labelName;
	}


	public void setLabelName(String labelName) {
		this.labelName = labelName;
	}


	public String getSnGenRuleName() {
		return snGenRuleName;
	}


	public void setSnGenRuleName(String snGenRuleName) {
		this.snGenRuleName = snGenRuleName;
	}


	public String getSnCheckRuleName() {
		return snCheckRuleName;
	}


	public void setSnCheckRuleName(String snCheckRuleName) {
		this.snCheckRuleName = snCheckRuleName;
	}
	
	
	
}

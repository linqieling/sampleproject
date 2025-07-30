package moredev.productionctrl.packmanage.packtacticsset.model.form;

import java.util.List;

/**
 * 
 * @ClassName: TacticsConnectForm
 * @Description: 包装策略设置关系表单
 * @author wangxiang
 * @date 2023-02-20 16:42:44
 */
public class TacticsConnectForm {

	//关联类型
	private String  type;
	
	//包装策略设置Id
	private String tacticsId;
	
	//关联客户id
	private List<String> custIds;
	
	//关联产品id
	private List<String> modelCodeIds;

	//关联工单id
	private List<String> projectIds;
	
	//关联机型
	private List<String> itemModels;
	
	
	

	public List<String> getItemModels() {
		return itemModels;
	}

	public void setItemModels(List<String> itemModels) {
		this.itemModels = itemModels;
	}

	public List<String> getProjectIds() {
		return projectIds;
	}

	public void setProjectIds(List<String> projectIds) {
		this.projectIds = projectIds;
	}

	public List<String> getModelCodeIds() {
		return modelCodeIds;
	}

	public void setModelCodeIds(List<String> modelCodeIds) {
		this.modelCodeIds = modelCodeIds;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public String getTacticsId() {
		return tacticsId;
	}

	public void setTacticsId(String tacticsId) {
		this.tacticsId = tacticsId;
	}

	public List<String> getCustIds() {
		return custIds;
	}

	public void setCustIds(List<String> custIds) {
		this.custIds = custIds;
	}

	
	
	
}

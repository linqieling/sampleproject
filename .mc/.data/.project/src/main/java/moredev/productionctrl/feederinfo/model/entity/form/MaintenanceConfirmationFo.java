package moredev.productionctrl.feederinfo.model.entity.form;

public class MaintenanceConfirmationFo {
 
 //状态
 private String state;
	
 //SN	
 private String feederSn;
 
 //确认结果
 private String confirmationResults;
 
 //组织机构
 private String dataAuth;
 
 //维修确认
 private String wxConfirm;

public String getFeederSn() {
	return feederSn;
}

public void setFeederSn(String feederSn) {
	this.feederSn = feederSn;
}

public String getConfirmationResults() {
	return confirmationResults;
}

public void setConfirmationResults(String confirmationResults) {
	this.confirmationResults = confirmationResults;
}

public String getDataAuth() {
	return dataAuth;
}

public void setDataAuth(String dataAuth) {
	this.dataAuth = dataAuth;
}

public String getWxConfirm() {
	return wxConfirm;
}

public void setWxConfirm(String wxConfirm) {
	this.wxConfirm = wxConfirm;
}

public String getState() {
	return state;
}

public void setState(String state) {
	this.state = state;
}




 
 
 
}

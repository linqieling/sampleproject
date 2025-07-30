package moredev.productionctrl.accefixture.acceitemrecord.model.entity;

import java.util.Date;

public class SnConfigDetailModel {
	//主键
		private String id;
		private String deptId;
		private String createUser;
		private Date createTime;
		private String editUser;
		private Date editTime;
		private String dataAuth;
		//码段 数据字典CODE_SEGMENT 1、数据源 2、文本 3、日期变量 4、流水号
		private String codeSegment;
		//条码配置id
		private String configureId;
		//配置顺序
		private Integer configureSeq;
		//数据源配置类型
		private String configureType;
		//数据源配置内容
		private String configureVal;
		//填充字符
		private String fillChar;
		//填充方式 数据字典FILL_TYPE 1、无填充 2、左填充 3、右填充
		private String fillType;
		//长度
		private Integer itemLen;
		//值
		private String itemValue;

	public String getMaxItemLen() {
		return maxItemLen;
	}

	public void setMaxItemLen(String maxItemLen) {
		this.maxItemLen = maxItemLen;
	}
	private String maxItemLen;
		//起始流水号
		private String startNum;
		//流水号计算标识
		private String startReset;
		//实际值 根据规则计算
		private String realValue;
		public String getId() {
			return id;
		}
		public void setId(String id) {
			this.id = id;
		}
		public String getDeptId() {
			return deptId;
		}
		public void setDeptId(String deptId) {
			this.deptId = deptId;
		}
		public String getCreateUser() {
			return createUser;
		}
		public void setCreateUser(String createUser) {
			this.createUser = createUser;
		}
		public Date getCreateTime() {
			return createTime;
		}
		public void setCreateTime(Date createTime) {
			this.createTime = createTime;
		}
		public String getEditUser() {
			return editUser;
		}
		public void setEditUser(String editUser) {
			this.editUser = editUser;
		}
		public Date getEditTime() {
			return editTime;
		}
		public void setEditTime(Date editTime) {
			this.editTime = editTime;
		}
		public String getDataAuth() {
			return dataAuth;
		}
		public void setDataAuth(String dataAuth) {
			this.dataAuth = dataAuth;
		}
		public String getCodeSegment() {
			return codeSegment;
		}
		public void setCodeSegment(String codeSegment) {
			this.codeSegment = codeSegment;
		}
		public String getConfigureId() {
			return configureId;
		}
		public void setConfigureId(String configureId) {
			this.configureId = configureId;
		}
		public Integer getConfigureSeq() {
			return configureSeq;
		}
		public void setConfigureSeq(Integer configureSeq) {
			this.configureSeq = configureSeq;
		}
		public String getConfigureType() {
			return configureType;
		}
		public void setConfigureType(String configureType) {
			this.configureType = configureType;
		}
		public String getConfigureVal() {
			return configureVal;
		}
		public void setConfigureVal(String configureVal) {
			this.configureVal = configureVal;
		}
		public String getFillChar() {
			return fillChar;
		}
		public void setFillChar(String fillChar) {
			this.fillChar = fillChar;
		}
		public String getFillType() {
			return fillType;
		}
		public void setFillType(String fillType) {
			this.fillType = fillType;
		}
		public Integer getItemLen() {
			return itemLen;
		}
		public void setItemLen(Integer itemLen) {
			this.itemLen = itemLen;
		}
		public String getItemValue() {
			return itemValue;
		}
		public void setItemValue(String itemValue) {
			this.itemValue = itemValue;
		}
		public String getStartNum() {
			return startNum;
		}
		public void setStartNum(String startNum) {
			this.startNum = startNum;
		}
		public String getStartReset() {
			return startReset;
		}
		public void setStartReset(String startReset) {
			this.startReset = startReset;
		}
		public String getRealValue() {
			return realValue;
		}
		public void setRealValue(String realValue) {
			this.realValue = realValue;
		}
}

package moredev.common.cls.print;

/**
 * @Title 物料sn操作记录类
 * @Description 打印日志表类
 * @ClassName PrintLog
 * @Author wzy
 * @Copyright: Copyright © 2011-2020 morewis
 * @ChangeLog: 2020-3-10 wzy 创建类
 * 			   2020-07-23 caojf 梳理修改为Double类型
 * 
 */
public class ItemSnLog {
	private String id;// id
	private String dataAuth;// 组织机构

	private String docNo;// 单据号
	private String docType;// 单据类型
	private String empName;// 作业员名字
	private String itemCode;// 物料料号
	private Double itemQty;// 物料数量
	private String itemSn;//物料SN
	private String itemName;//物料名称
	private String itemSpec;//物料规格
	
	private String operateType;// 作业类型
	private String operateCode;// 作业代码
	private String memo;//备注

	private String userId;
	private String userName;
	
	public ItemSnLog() {
		super();
		// TODO Auto-generated constructor stub
	}

	public ItemSnLog(String id, String dataAuth, String docNo, String docType, String empName, String itemCode,
			Double itemQty, String itemSn, String operateType, String operateCode, String memo, String userId,
			String userName,String itemName,String itemSpec) {
		super();
		this.id = id;
		this.dataAuth = dataAuth;
		this.docNo = docNo;
		this.docType = docType;
		this.empName = empName;
		this.itemCode = itemCode;
		this.itemQty = itemQty;
		this.itemSn = itemSn;
		this.operateType = operateType;
		this.operateCode = operateCode;
		this.memo = memo;
		this.userId = userId;
		this.userName = userName;
		this.itemName = itemName;
		this.itemSpec = itemSpec;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getDataAuth() {
		return dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public String getDocNo() {
		return docNo;
	}

	public void setDocNo(String docNo) {
		this.docNo = docNo;
	}

	public String getDocType() {
		return docType;
	}

	public void setDocType(String docType) {
		this.docType = docType;
	}

	public String getEmpName() {
		return empName;
	}

	public void setEmpName(String empName) {
		this.empName = empName;
	}

	public String getItemCode() {
		return itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public Double getItemQty() {
		return itemQty;
	}

	public void setItemQty(Double itemQty) {
		this.itemQty = itemQty;
	}

	public String getItemSn() {
		return itemSn;
	}

	public void setItemSn(String itemSn) {
		this.itemSn = itemSn;
	}

	public String getOperateType() {
		return operateType;
	}

	public void setOperateType(String operateType) {
		this.operateType = operateType;
	}

	public String getOperateCode() {
		return operateCode;
	}

	public void setOperateCode(String operateCode) {
		this.operateCode = operateCode;
	}

	public String getMemo() {
		return memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	public String getUserName() {
		return userName;
	}

	public void setUserName(String userName) {
		this.userName = userName;
	}

	public String getItemName() {
		return itemName;
	}

	public void setItemName(String itemName) {
		this.itemName = itemName;
	}

	public String getItemSpec() {
		return itemSpec;
	}

	public void setItemSpec(String itemSpec) {
		this.itemSpec = itemSpec;
	}
}

package moredev.systemmodel.datacollection.model.vo;

/**
 * 描述：数据采集输入信息初始化VO
 * 
 * @author wzy 2023-1-28
 */
public class CollectionTextTypeVo {
	// 输入信息
	private String inputString;
	// 类型区分 1：车间 2：仓库
	private String tftlType;
	// 指令选择
	private String mCmdCode;
	// 工作中心
	private String mWorkStationSn;
	// 仓库
	private String mWhCode;
	// 单据类型
	private String mDocType;
	// 单据
	private String mDocNo;
	// 当前动作 是输入还是初始化
	private String type;
	// 重量
	private String mWeight;

	private String mTgCode;
	// 是否打印
	private Boolean mIsPrint;

	public String getInputString() {
		return inputString;
	}

	public void setInputString(String inputString) {
		this.inputString = inputString;
	}

	public String getTftlType() {
		return tftlType;
	}

	public void setTftlType(String tftlType) {
		this.tftlType = tftlType;
	}

	public String getmCmdCode() {
		return mCmdCode;
	}

	public void setmCmdCode(String mCmdCode) {
		this.mCmdCode = mCmdCode;
	}

	public String getmWorkStationSn() {
		return mWorkStationSn;
	}

	public void setmWorkStationSn(String mWorkStationSn) {
		this.mWorkStationSn = mWorkStationSn;
	}

	public String getmWhCode() {
		return mWhCode;
	}

	public void setmWhCode(String mWhCode) {
		this.mWhCode = mWhCode;
	}

	public String getmDocType() {
		return mDocType;
	}

	public void setmDocType(String mDocType) {
		this.mDocType = mDocType;
	}

	public String getmDocNo() {
		return mDocNo;
	}

	public void setmDocNo(String mDocNo) {
		this.mDocNo = mDocNo;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public String getmWeight() {
		return mWeight;
	}

	public void setmWeight(String mWeight) {
		this.mWeight = mWeight;
	}

	public String getmTgCode() {
		return mTgCode;
	}

	public void setmTgCode(String mTgCode) {
		this.mTgCode = mTgCode;
	}

	public Boolean getmIsPrint() {
		return mIsPrint;
	}

	public void setmIsPrint(Boolean mIsPrint) {
		this.mIsPrint = mIsPrint;
	}

}

package moredev.productionctrl.feederinfo.model.entity.form;

import java.util.Date;

/**
 * 
 * @ClassName: MaintenanceInfoDTO
 * @Author: lcz
 * @Date: 2023年3月13日 上午9:47:46
 * @Version: v1.0.0
 * @Description: 保养信息表单对象
 * 
 */
public class MaintenanceInfoDTO {

	// 保养项目代码
	private String maintainItemCode;

	/**
	 * 保养项目名称
	 */
	private String maintainItemName;

	/**
	 * 保养方法
	 */
	private String maintainWay;

	/**
	 * 检验内容
	 */
	private String maintainContent;

	// 保养人
	private String maintainUser;

	// FEEDER_SN
	private String feederSn;

	// 保养时间
	private Date maintainTime;

	public String getMaintainItemCode() {
		return maintainItemCode;
	}

	public void setMaintainItemCode(String maintainItemCode) {
		this.maintainItemCode = maintainItemCode;
	}

	public String getMaintainWay() {
		return maintainWay;
	}

	public void setMaintainWay(String maintainWay) {
		this.maintainWay = maintainWay;
	}

	public String getMaintainContent() {
		return maintainContent;
	}

	public void setMaintainContent(String maintainContent) {
		this.maintainContent = maintainContent;
	}

	public String getMaintainUser() {
		return maintainUser;
	}

	public void setMaintainUser(String maintainUser) {
		this.maintainUser = maintainUser;
	}

	public String getFeederSn() {
		return feederSn;
	}

	public void setFeederSn(String feederSn) {
		this.feederSn = feederSn;
	}

	public Date getMaintainTime() {
		return maintainTime;
	}

	public void setMaintainTime(Date maintainTime) {
		this.maintainTime = maintainTime;
	}

	public String getMaintainItemName() {
		return maintainItemName;
	}

	public void setMaintainItemName(String maintainItemName) {
		this.maintainItemName = maintainItemName;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((feederSn == null) ? 0 : feederSn.hashCode());
		result = prime * result + ((maintainContent == null) ? 0 : maintainContent.hashCode());
		result = prime * result + ((maintainItemCode == null) ? 0 : maintainItemCode.hashCode());
		result = prime * result + ((maintainItemName == null) ? 0 : maintainItemName.hashCode());
		result = prime * result + ((maintainTime == null) ? 0 : maintainTime.hashCode());
		result = prime * result + ((maintainUser == null) ? 0 : maintainUser.hashCode());
		result = prime * result + ((maintainWay == null) ? 0 : maintainWay.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		MaintenanceInfoDTO other = (MaintenanceInfoDTO) obj;
		if (feederSn == null) {
			if (other.feederSn != null)
				return false;
		} else if (!feederSn.equals(other.feederSn))
			return false;
		if (maintainContent == null) {
			if (other.maintainContent != null)
				return false;
		} else if (!maintainContent.equals(other.maintainContent))
			return false;
		if (maintainItemCode == null) {
			if (other.maintainItemCode != null)
				return false;
		} else if (!maintainItemCode.equals(other.maintainItemCode))
			return false;
		if (maintainItemName == null) {
			if (other.maintainItemName != null)
				return false;
		} else if (!maintainItemName.equals(other.maintainItemName))
			return false;
		if (maintainTime == null) {
			if (other.maintainTime != null)
				return false;
		} else if (!maintainTime.equals(other.maintainTime))
			return false;
		if (maintainUser == null) {
			if (other.maintainUser != null)
				return false;
		} else if (!maintainUser.equals(other.maintainUser))
			return false;
		if (maintainWay == null) {
			if (other.maintainWay != null)
				return false;
		} else if (!maintainWay.equals(other.maintainWay))
			return false;
		return true;
	}

	@Override
	public String toString() {
		return "MaintenanceInfoDTO [maintainItemCode=" + maintainItemCode + ", maintainItemName=" + maintainItemName
				+ ", maintainWay=" + maintainWay + ", maintainContent=" + maintainContent + ", maintainUser="
				+ maintainUser + ", feederSn=" + feederSn + ", maintainTime=" + maintainTime + "]";
	}

	public MaintenanceInfoDTO() {
		super();
		// TODO Auto-generated constructor stub
	}

	public MaintenanceInfoDTO(String maintainItemCode, String maintainItemName, String maintainWay,
			String maintainContent, String maintainUser, String feederSn, Date maintainTime) {
		super();
		this.maintainItemCode = maintainItemCode;
		this.maintainItemName = maintainItemName;
		this.maintainWay = maintainWay;
		this.maintainContent = maintainContent;
		this.maintainUser = maintainUser;
		this.feederSn = feederSn;
		this.maintainTime = maintainTime;
	}

}

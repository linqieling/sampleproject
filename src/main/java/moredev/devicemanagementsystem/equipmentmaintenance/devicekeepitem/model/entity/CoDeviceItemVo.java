package moredev.devicemanagementsystem.equipmentmaintenance.devicekeepitem.model.entity;

import java.util.List;


import moredev.devicemanagementsystem.equipmentmaintenance.model.entity.CoDeviceItem;

public class CoDeviceItemVo extends CoDeviceItem{
	
	List<CoDeviceItem> detailListZero ;
	List<CoDeviceItem> detailListOne ;
	List<CoDeviceItem> detailListTwo ;
	List<CoDeviceItem> detailListThree ;
	List<CoDeviceItem> detailListFour ;
	List<CoDeviceItem> detailListFive ;

	String stype;
	
	//设备类型
	String itemType;

	//设备ID
	String deviceId;

	public String getDeviceId() {
		return deviceId;
	}

	public void setDeviceId(String deviceId) {
		this.deviceId = deviceId;
	}

	public String getStype() {
		return stype;
	}

	public void setStype(String stype) {
		this.stype = stype;
	}

	public String getItemType() {
		return itemType;
	}

	public void setItemType(String itemType) {
		this.itemType = itemType;
	}

	public List<CoDeviceItem> getDetailListZero() {
		return detailListZero;
	}

	public void setDetailListZero(List<CoDeviceItem> detailListZero) {
		this.detailListZero = detailListZero;
	}

	public List<CoDeviceItem> getDetailListOne() {
		return detailListOne;
	}

	public void setDetailListOne(List<CoDeviceItem> detailListOne) {
		this.detailListOne = detailListOne;
	}

	public List<CoDeviceItem> getDetailListTwo() {
		return detailListTwo;
	}

	public void setDetailListTwo(List<CoDeviceItem> detailListTwo) {
		this.detailListTwo = detailListTwo;
	}

	public List<CoDeviceItem> getDetailListThree() {
		return detailListThree;
	}

	public void setDetailListThree(List<CoDeviceItem> detailListThree) {
		this.detailListThree = detailListThree;
	}

	public List<CoDeviceItem> getDetailListFour() {
		return detailListFour;
	}

	public void setDetailListFour(List<CoDeviceItem> detailListFour) {
		this.detailListFour = detailListFour;
	}

	public List<CoDeviceItem> getDetailListFive() {
		return detailListFive;
	}

	public void setDetailListFive(List<CoDeviceItem> detailListFive) {
		this.detailListFive = detailListFive;
	}


	
	
}

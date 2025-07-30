package moredev.devicemanagementsystem.devicemanagement.devicelease.model.entity;

import java.util.ArrayList;
import java.util.List;


/**
 * 
 * @ClassName: AddDeviceFilectrlVO
 * @Description: 设备租借 新增文档管理  参数传递类
 * @author tianrui
 * @date 2023年1月5日
 *
 */
public class AddDeviceFilectrlVO {
	
	
	private CoDeviceRent coDeviceRent=new CoDeviceRent();
	private String fileType;
	private List<FileInfoVO>  fileInfoList=new ArrayList<>();
	public CoDeviceRent getCoDeviceRent() {
		return coDeviceRent;
	}

	public void setCoDeviceRent(CoDeviceRent coDeviceRent) {
		this.coDeviceRent = coDeviceRent;
	}

	public List<FileInfoVO> getFileInfoList() {
		return fileInfoList;
	}

	public void setFileInfoList(List<FileInfoVO> fileInfoList) {
		this.fileInfoList = fileInfoList;
	}

	public String getFileType() {
		return fileType;
	}

	public void setFileType(String fileType) {
		this.fileType = fileType;
	}


    
	
	
	

}

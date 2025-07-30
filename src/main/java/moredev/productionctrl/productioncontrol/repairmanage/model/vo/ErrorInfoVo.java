package moredev.productionctrl.productioncontrol.repairmanage.model.vo;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.file.model.UploadFileDetail;
import com.more.fw.api.orm.annotation.BussVirtualColumn;
import com.more.fw.api.orm.annotation.BussVirtualTable;

@BussVirtualTable
public class ErrorInfoVo {

	@BussVirtualColumn(alias = "ID")
	@JsonProperty("id")
	private String id;

	@BussVirtualColumn(alias = "ERROR_CODE")
	@JsonProperty("errorCode")
	private String errorCode;

	@BussVirtualColumn(alias = "ERROR_DESC")
	@JsonProperty("errorDesc")
	private String errorDesc;

	@BussVirtualColumn(alias = "EC_POINT")
	@JsonProperty("ecPoint")
	private String ecPoint;

	@BussVirtualColumn(alias = "GROUP_CODE")
	@JsonProperty("groupCode")
	private String groupCode;

	@BussVirtualColumn(alias = "GROUP_NAME")
	@JsonProperty("groupName")
	private String groupName;

	@BussVirtualColumn(alias = "WORK_STATION_ID")
	@JsonProperty("workStationId")
	private String workStationId;

	@BussVirtualColumn(alias = "WORK_STATION_SN")
	@JsonProperty("workStationSn")
	private String workStationSn;

	@BussVirtualColumn(alias = "AREA_NAME")
	@JsonProperty("areaName")
	private String areaName;

	@BussVirtualColumn(alias = "REPAIR_STATUS")
	@JsonProperty("repairStatus")
	private String repairStatus;

	@BussVirtualColumn(alias = "REPAIR_STATUS_NAME")
	@JsonProperty("repairStatusName")
	private String repairStatusName;

	@BussVirtualColumn(alias = "REPAIR_RESULT")
	@JsonProperty("repairResult")
	private String repairResult;

	@BussVirtualColumn(alias = "REPAIR_RESULT_NAME")
	@JsonProperty("repairResultName")
	private String repairResultName;

	@BussVirtualColumn(alias = "TEST_TIME")
	@JsonProperty("testTime")
	private String testTime;

	@BussVirtualColumn(alias = "TEST_USER")
	@JsonProperty("testUser")
	private String testUser;

	@BussVirtualColumn(alias = "TEST_USER_NAME")
	@JsonProperty("testUserName")
	private String testUserName;

	@BussVirtualColumn(alias = "ERROR_SOURCE")
	@JsonProperty("errorSource")
	private String errorSource;

	@BussVirtualColumn(alias = "ERROR_PHOTO")
	@JsonProperty("errorPhoto")
	private String errorPhoto;
	@BussVirtualColumn(alias = "ERROR_PHOTO_LIST")
	@JsonProperty("errorPhotoList")
	List<UploadFileDetail> errorPhotoList;

	/**
	 * 组件SN
	 */
	@BussVirtualColumn(alias = "KEYP_SN")
	@JsonProperty("keypSn")
	private String keypSn;
	
	public String getKeypSn() {
		return keypSn;
	}

	public void setKeypSn(String keypSn) {
		this.keypSn = keypSn;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getErrorCode() {
		return errorCode;
	}

	public void setErrorCode(String errorCode) {
		this.errorCode = errorCode;
	}

	public String getErrorDesc() {
		return errorDesc;
	}

	public void setErrorDesc(String errorDesc) {
		this.errorDesc = errorDesc;
	}

	public String getEcPoint() {
		return ecPoint;
	}

	public void setEcPoint(String ecPoint) {
		this.ecPoint = ecPoint;
	}

	public String getGroupCode() {
		return groupCode;
	}

	public void setGroupCode(String groupCode) {
		this.groupCode = groupCode;
	}

	public String getGroupName() {
		return groupName;
	}

	public void setGroupName(String groupName) {
		this.groupName = groupName;
	}


	public String getWorkStationId() {
		return workStationId;
	}

	public void setWorkStationId(String workStationId) {
		this.workStationId = workStationId;
	}

	public String getWorkStationSn() {
		return workStationSn;
	}

	public void setWorkStationSn(String workStationSn) {
		this.workStationSn = workStationSn;
	}

	public String getAreaName() {
		return areaName;
	}

	public void setAreaName(String areaName) {
		this.areaName = areaName;
	}

	public String getRepairStatus() {
		return repairStatus;
	}

	public void setRepairStatus(String repairStatus) {
		this.repairStatus = repairStatus;
	}

	public String getRepairStatusName() {
		return repairStatusName;
	}

	public void setRepairStatusName(String repairStatusName) {
		this.repairStatusName = repairStatusName;
	}

	public String getRepairResult() {
		return repairResult;
	}

	public void setRepairResult(String repairResult) {
		this.repairResult = repairResult;
	}

	public String getRepairResultName() {
		return repairResultName;
	}

	public void setRepairResultName(String repairResultName) {
		this.repairResultName = repairResultName;
	}

	public String getTestTime() {
		return testTime;
	}

	public void setTestTime(String testTime) {
		this.testTime = testTime;
	}

	public String getTestUser() {
		return testUser;
	}

	public void setTestUser(String testUser) {
		this.testUser = testUser;
	}

	public String getTestUserName() {
		return testUserName;
	}

	public void setTestUserName(String testUserName) {
		this.testUserName = testUserName;
	}

	public String getErrorSource() {
		return errorSource;
	}

	public void setErrorSource(String errorSource) {
		this.errorSource = errorSource;
	}

	public String getErrorPhoto() {
		return errorPhoto;
	}

	public void setErrorPhoto(String errorPhoto) {
		this.errorPhoto = errorPhoto;
	}

	public List<UploadFileDetail> getErrorPhotoList() {
		return errorPhotoList;
	}

	public void setErrorPhotoList(List<UploadFileDetail> errorPhotoList) {
		this.errorPhotoList = errorPhotoList;
	}

}

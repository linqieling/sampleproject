package moredev.mesinfo.productionplan.productiontasks.model.vo;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;

/**
 * @Description:TODO
 * @version 1.0
 * @author hqj
 * @date 2023年2月9日 下午5:38:38
 */
public class EsopInfoVo {

	@Column(name = "FILE_CODE")
	@JsonProperty("fileCode")
	private String fileCode;

	@Column(name = "FILE_NAME")
	@JsonProperty("fileName")
	private String fileName;

	@Column(name = "FILE_VER")
	@JsonProperty("fileVer")
	private String fileVer;

	@Column(name = "GROUP_NAME")
	@JsonProperty("groupName")
	private String groupName;

	@Column(name = "ANNEX_GROUP")
	@JsonProperty("annexGroup")
	private String annexGroup;

	@Column(name = "ANNEX")
	@JsonProperty("annex")
	private List<String> annex;

	@Column(name = "IS_DEFAULT")
	@JsonProperty("isDefault")
	private String isDefault;

	@Column(name = "IS_VALID")
	@JsonProperty("isValid")
	private String isValid;

	public String getFileCode() {
		return fileCode;
	}

	public void setFileCode(String fileCode) {
		this.fileCode = fileCode;
	}

	public String getFileName() {
		return fileName;
	}

	public void setFileName(String fileName) {
		this.fileName = fileName;
	}

	public String getFileVer() {
		return fileVer;
	}

	public void setFileVer(String fileVer) {
		this.fileVer = fileVer;
	}

	public String getGroupName() {
		return groupName;
	}

	public void setGroupName(String groupName) {
		this.groupName = groupName;
	}


	public List<String> getAnnex() {
		return annex;
	}

	public void setAnnex(List<String> annex) {
		this.annex = annex;
	}

	public String getIsDefault() {
		return isDefault;
	}

	public void setIsDefault(String isDefault) {
		this.isDefault = isDefault;
	}

	public String getIsValid() {
		return isValid;
	}

	public void setIsValid(String isValid) {
		this.isValid = isValid;
	}

	public String getAnnexGroup() {
		return annexGroup;
	}

	public void setAnnexGroup(String annexGroup) {
		this.annexGroup = annexGroup;
	}

}


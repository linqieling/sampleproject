package moredev.mesinfo.productionplan.productiontasks.model.vo;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;

import moredev.mesinfo.productionplan.productiontasks.model.entity.PmMoBase;

public class OnlineVo extends PmMoBase{
	
	@Column(name = "DATA_ID")
	@JsonProperty("dataId")
	private String dataId;

	@Column(name = "COVER_FLAG")
	@JsonProperty("coverFlag")
	private String coverFlag;
	
	@Column(name = "PREPARE_FLAG")
	@JsonProperty("prepareFlag")
	private String prepareFlag;
	
	@Column(name = "DEVICE_VO_LIST")
	@JsonProperty("deviceVoList")
	private List<CoDeviceVo> deviceVoList;
	
	@Column(name = "MATERIAL_LIST")
	@JsonProperty("materialList")
	private List<MaterialDetaiVo> materialList;

	@Column(name = "MODEL_CODE")
	@JsonProperty("modelCode")
	private String modelCode;
	
	public String getDataId() {
		return dataId;
	}

	public void setDataId(String dataId) {
		this.dataId = dataId;
	}

	public String getCoverFlag() {
		return coverFlag;
	}

	public void setCoverFlag(String coverFlag) {
		this.coverFlag = coverFlag;
	}
	
	

	public String getPrepareFlag() {
		return prepareFlag;
	}

	public void setPrepareFlag(String prepareFlag) {
		this.prepareFlag = prepareFlag;
	}

	public List<CoDeviceVo> getDeviceVoList() {
		return deviceVoList;
	}

	public void setDeviceVoList(List<CoDeviceVo> deviceVoList) {
		this.deviceVoList = deviceVoList;
	}

	public List<MaterialDetaiVo> getMaterialList() {
		return materialList;
	}

	public void setMaterialList(List<MaterialDetaiVo> materialList) {
		this.materialList = materialList;
	}

	public String getModelCode() {
		return modelCode;
	}

	public void setModelCode(String modelCode) {
		this.modelCode = modelCode;
	}
	
	
	
}

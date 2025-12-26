package moredev.mesinfo.productionplan.productiontasks.model.dto;

import java.util.List;

import moredev.wmsinfo.retrievalmanagement.model.entity.WmsOutstockItem;

/**
 * @Description:TODO
 * @version 1.0
 * @author cqf
 * @date 2024年9月9日 下午10:55:10
 */
public class OutMaterialApplyDTO {
	
	/**
	 * 工单信息ID
	 */
	private String id;

	/**
	 * 工单号
	 */
	private String projectNo;
	
	/**
	 * 产品料号
	 */
	private String productCode;
	
	/**
	 * 产品规格
	 */
	private String productSpec;
	
	/**
	 * 产品版本
	 */
	private String productVer;
	/**
	 * 申请套数
	 */
	private Integer applyNum;
	/**
	 * 区域编码
	 */
	private String areaSn;
	
	/**
	 * 物料信息
	 */
	private List<OutMaterialDetailDTO> materialList;
	
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getProjectNo() {
		return projectNo;
	}
	public void setProjectNo(String projectNo) {
		this.projectNo = projectNo;
	}
	public Integer getApplyNum() {
		return applyNum;
	}
	public void setApplyNum(Integer applyNum) {
		this.applyNum = applyNum;
	}
	public String getAreaSn() {
		return areaSn;
	}
	public void setAreaSn(String areaSn) {
		this.areaSn = areaSn;
	}
	public List<OutMaterialDetailDTO> getMaterialList() {
		return materialList;
	}
	public void setMaterialList(List<OutMaterialDetailDTO> materialList) {
		this.materialList = materialList;
	}
	public String getProductCode() {
		return productCode;
	}
	public void setProductCode(String productCode) {
		this.productCode = productCode;
	}
	public String getProductSpec() {
		return productSpec;
	}
	public void setProductSpec(String productSpec) {
		this.productSpec = productSpec;
	}
	public String getProductVer() {
		return productVer;
	}
	public void setProductVer(String productVer) {
		this.productVer = productVer;
	}
	
}


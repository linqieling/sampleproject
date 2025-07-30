package moredev.productionctrl.productioncontrol.reworkmanage.model.form;

import java.math.BigDecimal;
import java.util.List;

import moredev.productionctrl.productioncontrol.reworkmanage.model.entity.ReworkDetail;

public class ReworkDetailForm {
	
	private	String moNumber  ;//制令单
	private String modelCodeId;//产品料号
	private String modelVer ;//产品版本
	private String proLot ;//检验单号
	private String conSn ;//容器SN
	private String proSn  ;//产品SN 
	private String reworkType;//返工类型 1：车间产品 2：库存产品
	
	private String reworkId;//返工单主键	
	
	private BigDecimal reworkQty; //返工计划数
	
	private String memo;//备注
	private String reworkSituation ;//返工情况
	
	private String reworkTime ;//返工耗时
	
	private List<ReworkDetail> detailList;
	
	
	
	public String getMemo() {
		return memo;
	}
	public void setMemo(String memo) {
		this.memo = memo;
	}
	public String getReworkSituation() {
		return reworkSituation;
	}
	public void setReworkSituation(String reworkSituation) {
		this.reworkSituation = reworkSituation;
	}
	public String getReworkTime() {
		return reworkTime;
	}
	public void setReworkTime(String reworkTime) {
		this.reworkTime = reworkTime;
	}
	public String getReworkId() {
		return reworkId;
	}
	public void setReworkId(String reworkId) {
		this.reworkId = reworkId;
	}
	public BigDecimal getReworkQty() {
		return reworkQty;
	}
	public void setReworkQty(BigDecimal reworkQty) {
		this.reworkQty = reworkQty;
	}
	public List<ReworkDetail> getDetailList() {
		return detailList;
	}
	public void setDetailList(List<ReworkDetail> detailList) {
		this.detailList = detailList;
	}
	public String getMoNumber() {
		return moNumber;
	}
	public void setMoNumber(String moNumber) {
		this.moNumber = moNumber;
	}
	public String getModelCodeId() {
		return modelCodeId;
	}
	public void setModelCodeId(String modelCodeId) {
		this.modelCodeId = modelCodeId;
	}
	public String getModelVer() {
		return modelVer;
	}
	public void setModelVer(String modelVer) {
		this.modelVer = modelVer;
	}
	public String getProLot() {
		return proLot;
	}
	public void setProLot(String proLot) {
		this.proLot = proLot;
	}
	public String getConSn() {
		return conSn;
	}
	public void setConSn(String conSn) {
		this.conSn = conSn;
	}
	public String getProSn() {
		return proSn;
	}
	public void setProSn(String proSn) {
		this.proSn = proSn;
	}
	public String getReworkType() {
		return reworkType;
	}
	public void setReworkType(String reworkType) {
		this.reworkType = reworkType;
	}
	
	
	
}

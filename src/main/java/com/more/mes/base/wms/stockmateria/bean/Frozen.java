package com.more.mes.base.wms.stockmateria.bean;

import java.util.List;




/**
 * @ClassName	Frozen
 * @Description: 冻结解冻对象
 * @version v1.0
 * @author lgh
 * @date 2022年10月20日上午10:00:00
 */
public class Frozen {

	private Integer id;
	private String frozenmflag; //冻结标志
	private String itemSns;		//物料SN
	private String connectDoc;
	private String inspectSn;	
	private String freezeMemo;	//冻结说明
	private String thawMemo;  //解冻说明
	private List<FreeseInfo> freeseInfos;
	public Integer getId() {
		return id;
	}
	public void setId(Integer id) {
		this.id = id;
	}
	public String getFrozenmflag() {
		return frozenmflag;
	}
	public void setFrozenmflag(String frozenmflag) {
		this.frozenmflag = frozenmflag;
	}
	public String getItemSns() {
		return itemSns;
	}
	public void setItemSns(String itemSns) {
		this.itemSns = itemSns;
	}
	public String getConnectDoc() {
		return connectDoc;
	}
	public void setConnectDoc(String connectDoc) {
		this.connectDoc = connectDoc;
	}
	public String getInspectSn() {
		return inspectSn;
	}
	public void setInspectSn(String inspectSn) {
		this.inspectSn = inspectSn;
	}
	public String getFreezeMemo() {
		return freezeMemo;
	}
	public void setFreezeMemo(String freezeMemo) {
		this.freezeMemo = freezeMemo;
	}
	public List<FreeseInfo> getFreeseInfos() {
		return freeseInfos;
	}
	public void setFreeseInfos(List<FreeseInfo> freeseInfos) {
		this.freeseInfos = freeseInfos;
	}
	public void setThawMemo(String thawMemo) {
		this.thawMemo = thawMemo;
	}	
	public String getThawMemo() {
		return thawMemo;
	}
	
}

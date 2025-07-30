package com.more.mes.base.qm.mrb.reviewer.vo;

import java.util.List;


import moredev.defaultmodule.mrbitem.model.entity.QmMrbAuditUser;
/**
 * 
 * @author 作者 : cgc
 * @version 创建时间：2022年11月15日 下午3:54:58
 * @description
 */
public class QmMrbAuditUserVo  extends QmMrbAuditUser{
	
	List<QmMrbAuditUser> detailList ;
	
	public List<QmMrbAuditUser> getDetailList() {
		return detailList;
	}

	public void setDetailList(List<QmMrbAuditUser> detailList) {
		this.detailList = detailList;
	}
	
}

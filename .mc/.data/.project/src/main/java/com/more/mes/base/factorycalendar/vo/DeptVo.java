package com.more.mes.base.factorycalendar.vo;


import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.api.orm.DaoSupport;
import com.more.fw.sdk.ServiceFacade;

import net.bytebuddy.asm.Advice.This;

/**
 * 组织机构vo对象
 * @author 罗青寒
 *
 */
public class DeptVo{
	
	/**
	 * ID
	 */
	private String id;
	//组织名称
	private String authName;
	//组织代码
	private String authCode;
	//组织类型
	private String areaType;
	//车间集合
	private List<AreaVo> children = new ArrayList<AreaVo>();
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getAuthName() {
		return authName;
	}
	public void setAuthName(String authName) {
		this.authName = authName;
	}
	public String getAuthCode() {
		return authCode;
	}
	public void setAuthCode(String authCode) {
		this.authCode = authCode;
	}
	public String getAreaType() {
		return areaType;
	}
	public void setAReaType(String areaType) {
		this.areaType = areaType;
	}
	public List<AreaVo> getChildren() {
		return children;
	}
	public void setChildren(List<AreaVo> children) {
		this.children = children;
	}
	
	
}
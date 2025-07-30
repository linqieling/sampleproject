package com.more.mes.base.factorycalendar.vo;

import java.util.ArrayList;
import java.util.List;

/**
 * 组织机构vo对象
 * @author 罗青寒
 *
 */
public class AreaVo{
	
	/**
	 * ID
	 */
	private String id;
	//组织名称
	private String areaName;
	//组织代码
	private String areaCode;
	//组织类型
	private String areaType;

	// 线体集合
	private List<AreaVo> children = new ArrayList<AreaVo>();

	public List<AreaVo> getChildren() {
		return children;
	}

	public void setChildren(List<AreaVo> children) {
		this.children = children;
	}
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getAreaName() {
		return areaName;
	}
	public void setAreaName(String areaName) {
		this.areaName = areaName;
	}
	public String getAreaCode() {
		return areaCode;
	}
	public void setAreaCode(String areaCode) {
		this.areaCode = areaCode;
	}
	public String getAreaType() {
		return areaType;
	}
	public void setAreaType(String areaType) {
		this.areaType = areaType;
	}
	
	
}
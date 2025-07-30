package moredev.agv.container.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;

/**
 * 
 * @Title AGV仓库建模Vo
 * @description AGV仓库建模Vo
 * @ClassName WmsAreaAgvVo.java
 * @author mkc
 * @version 1.0 developer 2023年6月9日 下午3:00:59 created
 * @see WmsAreaAgvVo.java
 * @since 2023年6月9日 下午3:00:59
 * @Copyright: Copyright (c) 2023
 * @Company: morelean
 */
public class WmsAreaAgvVo {
	/**
	 * 主键
	 */
	@Column(name = "ID", pk = true)
	@JsonProperty("id")
	private String id;

	/**
	 * 名称
	 */
	@Column(name = "AREA_NAME")
	@JsonProperty("areaName")
	private String areaName;
	/**
	 * 编码
	 */
	@Column(name = "AREA_SN")
	@JsonProperty("areaSn")
	private String areaSn;

	/**
	 * AGV仓库配置的楼层
	 */
	@Column(name = "FLOOR")
	@JsonProperty("floor")
	private String floor;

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

	public String getAreaSn() {
		return areaSn;
	}

	public void setAreaSn(String areaSn) {
		this.areaSn = areaSn;
	}

	public String getFloor() {
		return floor;
	}

	public void setFloor(String floor) {
		this.floor = floor;
	}
	
}


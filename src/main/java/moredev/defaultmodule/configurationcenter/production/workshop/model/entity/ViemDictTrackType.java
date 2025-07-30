package moredev.defaultmodule.configurationcenter.production.workshop.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
 * 描述：数据字典SMT轨道虚拟表模型
 * @author lj
 * 2024-04-30
 */
@BussVirtualTable
@DataVersion
public class ViemDictTrackType {

	/**
	* 编码
	*/
	@BussVirtualColumn(alias = "CODE")
	@JsonProperty("code")
	private String code;
	/**
	* 编码值
	*/
	@BussVirtualColumn(alias = "VALUE")
	@JsonProperty("value")
	private String value;
	/**
	* 是否双轨
	*/
	@BussVirtualColumn(alias = "IS_TWO_TRACK")
	@JsonProperty("isTwoTrack")
	private String isTwoTrack;

	public String getCode() {
		return this.code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public String getValue() {
		return this.value;
	}

	public void setValue(String value) {
		this.value = value;
	}

	public String getIsTwoTrack() {
		return this.isTwoTrack;
	}

	public void setIsTwoTrack(String isTwoTrack) {
		this.isTwoTrack = isTwoTrack;
	}


}
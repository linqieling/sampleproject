package moredev.productionctrl.packmanage.packtacticsset.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：数据字典_模板分类模型
* @author cgc
* 2023-05-31
*/
@BussVirtualTable
@DataVersion
public class DictValLabelSort   {

	/**
	* DICT_VAL_ID
	*/
	@BussVirtualColumn(alias = "DICT_VAL_ID")
	@JsonProperty("dictValId")
	private String dictValId;
	/**
	* DICT_ID
	*/
	@BussVirtualColumn(alias = "DICT_ID")
	@JsonProperty("dictId")
	private String dictId;
	/**
	* DICT_CODE
	*/
	@BussVirtualColumn(alias = "DICT_CODE")
	@JsonProperty("dictCode")
	private String dictCode;
	/**
	* 明细项编码
	*/
	@BussVirtualColumn(alias = "CODE")
	@JsonProperty("code")
	private String code;
	/**
	* 明细项编码值
	*/
	@BussVirtualColumn(alias = "VALUE")
	@JsonProperty("value")
	private String value;

	public String getDictValId() {
		return this.dictValId;
	}

	public void setDictValId(String dictValId) {
		this.dictValId = dictValId;
	}

	public String getDictId() {
		return this.dictId;
	}

	public void setDictId(String dictId) {
		this.dictId = dictId;
	}

	public String getDictCode() {
		return this.dictCode;
	}

	public void setDictCode(String dictCode) {
		this.dictCode = dictCode;
	}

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


}
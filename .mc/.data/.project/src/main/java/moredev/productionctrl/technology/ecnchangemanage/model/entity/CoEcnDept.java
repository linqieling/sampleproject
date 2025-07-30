package moredev.productionctrl.technology.ecnchangemanage.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;
import com.more.fw.api.orm.annotation.DataVersion;
import com.more.fw.api.orm.annotation.Table;
@Table("SY_DEPT")
@DataVersion
public class CoEcnDept{
	
	
	/**
	* 主键
	*/
	@Column(name = "ID", pk = true)
	@JsonProperty("id")
	private String id;

	/**
	* 创建人
	*/
	@Column(name = "NAME")
	@JsonProperty("name")
	private String name;

	public String getId() {
		return this.id;
	}

	public void setId(String id) {
		this.id = id;
		
	}
	
	public String getName() {
		return this.name;
	}

	public void setName(String name) {
		this.name = name;
		
	}

	

}

package moredev.datacenter.warehousedata.model.entity;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;

/**
* 描述：库存周转率分析实体类
* @author zwn
* 2023-1-05
*/
public class StockTurnover {

	
	/**
	* 
	*/
	@Column(name = "CREATE_TIME")
	@JsonProperty("createTime")
	private Date createTime;
	
	
	
}

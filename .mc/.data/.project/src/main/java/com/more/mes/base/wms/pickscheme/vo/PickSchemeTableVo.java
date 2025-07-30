/**  
 * @Title: PickSchemeTableVo.java
 * @Description: TODO
 * @author chs
 * @date 2022-09-26 02:14:39 
 */ 
package com.more.mes.base.wms.pickscheme.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;

/**  
 * @ClassName: PickSchemeTableVo
 * @Description: 拣货策略策略信息
 * @author chs
 * @date 2022-09-26 02:14:39 
*/

public class PickSchemeTableVo {
	
	@Column(name = "ORDER_BY")
	@JsonProperty("orderBy")
	private String orderBy;
	
	@Column(name = "FIFO_DAY")
	@JsonProperty("fifoDay")
	private String fifoDay;
	
	@Column(name = "TACTICS_NAME")
	@JsonProperty("tacticsName")
	private String tacticsName;
	
	@Column(name = "TACTICS_DESC")
	@JsonProperty("tacticsDesc")
	private String tacticsDesc;

	public String getOrderBy() {
		return orderBy;
	}

	public void setOrderBy(String orderBy) {
		this.orderBy = orderBy;
	}

	public String getFifoDay() {
		return fifoDay;
	}

	public void setFifoDay(String fifoDay) {
		this.fifoDay = fifoDay;
	}

	public String getTacticsName() {
		return tacticsName;
	}

	public void setTacticsName(String tacticsName) {
		this.tacticsName = tacticsName;
	}
	
	public String getTacticsDesc() {
		return tacticsDesc;
	}

	public void setTacticsDesc(String tacticsDesc) {
		this.tacticsDesc = tacticsDesc;
	}
}

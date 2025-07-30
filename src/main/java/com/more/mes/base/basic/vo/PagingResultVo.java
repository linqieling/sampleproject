package com.more.mes.base.basic.vo;



import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;
import com.more.fw.api.pager.PagingResult;
/**
 * @Description:继承分页实体类，添加total字段，给前端赋值
 * @version 1.0
 * @author wzy
 * @date 2022年9月28日 下午3:52:09
 */
public class PagingResultVo<T> extends PagingResult{
	
	@Column(name = "TOTAL")
	@JsonProperty("total")
	private long total;
	
	
	public PagingResultVo() {
		super();
		// TODO Auto-generated constructor stub
	}

	public long getTotal() {
		return total;
	}

	public void setTotal(long total) {
		this.total = total;
	}

	
	
	
}

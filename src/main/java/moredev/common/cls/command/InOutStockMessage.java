package moredev.common.cls.command;

import java.io.Serializable;

/**
 * @Title 指令系统-出入库消息
 * @Description 指令系统-出入库消息
 * @ClassName InOutStockMessage
 * @Author wzy
 * @ChangeLog: 2019-5-19 wzy 创建类
 */
public class InOutStockMessage implements Serializable {

	private String itemId;// 物料详情id

	private Integer inOutQTY;// 出/入库数量

	private Integer inOutHandoverQTY;// 出/入库交接数量

	public InOutStockMessage() {
		super();
		// TODO Auto-generated constructor stub
	}

	public String getItemId() {
		return itemId;
	}

	public void setItemId(String itemId) {
		this.itemId = itemId;
	}

	public Integer getInOutQTY() {
		return inOutQTY;
	}

	public void setInOutQTY(Integer inOutQTY) {
		this.inOutQTY = inOutQTY;
	}

	public Integer getInOutHandoverQTY() {
		return inOutHandoverQTY;
	}

	public void setInOutHandoverQTY(Integer inOutHandoverQTY) {
		this.inOutHandoverQTY = inOutHandoverQTY;
	}

}

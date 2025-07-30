package moredev.common.cls.command;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;

/**
 * @author caojf
 * @Title 消息类
 * @Description 〈功能详细描述〉
 * @ClassName
 * @Copyright: Copyright (c) 2017
 * @Company: morelean
 * @see
 * @since
 * @ChangeLog: 2019-5-19 wzy 调整 setExpandMessage 方法
 */
public class CommandMessage implements Serializable {
	// 返回的消息
	private String returnMessage;
	// 扩展消息##分割
	private String expandMessage;
	// 提示的消息
	private String tipsMessage;
	// OK|NG TRUE|FALSE
	private Boolean flag;
	// 输入的内容
	private String inputString;
	// 默认的输入
	private String defaultInput;

	// 打印的消息
	private List<CommandPrintMessage> printMessageList;

	// 出/入库的消息
	private List<InOutStockMessage> inOutMessageList;

	// 制令单的消息
	private CommandMoNumberMessage moNumberMessage;

	// 产品SN 通过返回消息获取 需要在指令里面带上该数据
	private String productSn;

	public String getInputString() {
		return inputString;
	}

	public void setInputString(String inputString) {
		this.inputString = inputString;
	}

	public String getReturnMessage() {
		return returnMessage;
	}

	public void setReturnMessage(String returnMessage) {
		String[] returnMessags = returnMessage.split("##");
		this.returnMessage = returnMessags[0];
	}

	public String getTipsMessage() {
		return tipsMessage;
	}

	public void setTipsMessage(String tipsMessage) {
		this.tipsMessage = tipsMessage;
	}

	public Boolean getFlag() {
		return flag;
	}

	public void setFlag(Boolean flag) {
		this.flag = flag;
	}

	public String getDefaultInput() {
		return defaultInput;
	}

	public void setDefaultInput(String defaultInput) {
		this.defaultInput = defaultInput;
	}

	public List<CommandPrintMessage> getPrintMessage() {
		return printMessageList;
	}

	public void setPrintMessage(List<CommandPrintMessage> printMessageList) {
		this.printMessageList = printMessageList;
	}

	public List<InOutStockMessage> getInOutMessageList() {
		return inOutMessageList;
	}

	public void setInOutMessageList(List<InOutStockMessage> inOutMessageList) {
		this.inOutMessageList = inOutMessageList;
	}

	public String getProductSn() {
		return productSn == null ? "" : productSn;
	}

	public void setProductSn(String productSn) {
		this.productSn = productSn;
	}

	public String getExpandMessage() {
		return expandMessage;
	}

	public CommandMoNumberMessage getMoNumberMessage() {
		return moNumberMessage;
	}

	public void setMoNumberMessage(CommandMoNumberMessage moNumberMessage) {
		this.moNumberMessage = moNumberMessage;
	}

	/**
	 * @Description: 对存储过程返回的res消息做调整
	 * @Param: expandMessage --RES消息
	 * @Return:
	 * @Author: cjf
	 * @ChangeLog: 2020-5-19 wzy 修改方法---添加单据亮灯，灭灯指令，出/入库RES调整
	 */
	public void setExpandMessage(String expandMessage) {
		this.expandMessage = expandMessage;
		String[] expandMessages = expandMessage.split("##");
		printMessageList = new ArrayList<CommandPrintMessage>();
		inOutMessageList = new ArrayList<InOutStockMessage>();
		productSn = "";
		this.setReturnMessage(expandMessage);
		for (String msg : expandMessages) {
			// 打印数据
			if (msg.indexOf("PRINT") == 0) {
				msg = msg.replace("PRINT:", "");
				String[] p = msg.split(",");
				try {
					CommandPrintMessage pm = new CommandPrintMessage();
					pm.setTemplate(p[0]);
					pm.setPrintCount(p[1]);
					pm.setPrintSeq(p[2]);
					pm.setInputString(p[3]);
					printMessageList.add(pm);
				} catch (Exception ex) {

				}
			}

			// 制令单数据
			if (msg.indexOf("1&") == 0) {
				msg = msg.replace("1&", "");
				msg = msg.replace("&", "");
				try {
					moNumberMessage = new CommandMoNumberMessage();
					if (msg.contains(",")) {
						String[] p = msg.split(",");
						moNumberMessage.setMoNumber(p[0]);
						moNumberMessage.setLoginName(p[1]);
					} else {
						moNumberMessage.setMoNumber(msg);
					}
				} catch (Exception ex) {

				}
			}

			// 产品SN
			if (msg.indexOf("M_SN") == 0) {
				msg = msg.replace("M_SN:", "");
				productSn = msg;
			}
			// 单据亮灯，灭灯指令使用
			// 判断是否在返回信息中存在PDA_LED_OPT
			if (msg.indexOf("PDA_LED_OPT") != -1) {
				Map maps = null;
				// 截取返回信息数据 xxx&xxx&xxx
				String str1 = msg.substring(0, msg.indexOf("["));
				String str2 = msg.substring(str1.length() + 1, msg.indexOf("]"));
				// 通过& 截取为数组 xxx[0]-->亮灯，灭灯标识，xxx[1]-->单号 xxx[2]-->组织机构
				String[] docStr = str2.split("&&");
				if (docStr[0].equals("BACKUP_TURN_ON")) {
					// 亮灯
					// maps = BussWmsArea.getLightUp(docStr[1], docStr[2]);
				} else if (docStr[0].equals("BACKUP_TURN_OFF")) {
					// 灭灯
					// maps = BussWmsArea.getLightOff(docStr[1], docStr[2]);
				} else {
					maps.put("RES", "亮灯或者灭灯失败");
				}
				// 将亮灯灭灯都返回得信息写入，回传
				if (maps != null && !maps.isEmpty()) {
					this.returnMessage = maps.get("RES").toString();
				}

				// 判断，是否OK：NG，改变前台文本框得颜色
				this.flag = maps.get("RES").toString().indexOf("OK") != -1 ? true : false;
			}
			// 截取出/入库 物料料号详情ID，出/入库数量，出/入库交接数量 --固定格式
			// msg="RES := RES ||
			// $BITEM_INFO:aff0ad62a537404593e80064d4a8eb8d,100,200$E";//测试数据
			// 20210108 CSJ 返回数据为json格式 修改解析方法
			// $B{"chkLog":"true","Message":"获取数据成功","Content":[{"id":"9c7c82d73c4e4762b6265488dc89c443","num":"21","handoverNum":"20"}]}$E

			if (msg.indexOf("$B") > -1 && msg.indexOf("$E") > -1) {// $B 开始标记，$E 结束标记
				// 截取返回信息数据 xxx,xxx,xxx
				String str1 = msg.substring(0, msg.indexOf("$B"));
				this.returnMessage = str1;
				String str2 = msg.substring(str1.length() + 2, msg.indexOf("$E"));
				Map maps = JsonKit.jsonToMap(str2, String.class, Object.class);
				// JSONObject jsonObject = JSONObject.fromObject(str2);
//				JSONObject jsonObject = JSONObject.fromObject(str2);
				List<Map<String, Object>> conList = new ArrayList<Map<String, Object>>();
				conList = (List<Map<String, Object>>) maps.get("ItemInfo");
				Map<String, Object> map = null;
				if (conList != null) {
					map = conList.get(0);
				}
				// String[] docStr = str2.split(",");
				try {
					if (map != null) {
						// 创建出/入库对象
						InOutStockMessage inOutStockMessage = new InOutStockMessage();
						// 物料料号详情ID
						if (map.get("id") != null) {
							inOutStockMessage.setItemId(map.get("id").toString());
						}
						// 出/入库数量
						if (map.get("num") != null) {
							inOutStockMessage.setInOutQTY(StrKit.isBlank(String.valueOf(map.get("num"))) ? 0
									: new Double(map.get("num").toString()).intValue());
						}
						// 出/入库交接数量
						if (map.get("handoverNum") != null) {
							inOutStockMessage.setInOutHandoverQTY(StrKit.isBlank(map.get("handoverNum").toString()) ? 0
									: new Double(map.get("handoverNum").toString()).intValue());
						}
						// 存入list
						inOutMessageList.add(inOutStockMessage);

					}
				} catch (Exception ex) {
				}
			}
		}
	}

}

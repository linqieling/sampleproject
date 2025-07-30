package moredev.common.cls.command;

import java.io.Serializable;

/**
 * @author caojf
 * @Title 制令单信息类
 * @Description 〈功能详细描述〉
 * @ClassName
 * @Copyright: Copyright (c) 2017
 * @Company: morelean
 * @see
 * @since
 * @ChangeLog: 2019-5-19 wzy 调整 setExpandMessage 方法
 */
public class CommandMoNumberMessage implements Serializable {
	// 制令单号
	private String moNumber;
	private String loginName;

	public String getMoNumber() {
		return moNumber;
	}

	public void setMoNumber(String moNumber) {
		this.moNumber = moNumber;
	}

	public String getLoginName() {
		return loginName;
	}

	public void setLoginName(String loginName) {
		this.loginName = loginName;
	}
}

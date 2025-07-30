package moredev.configinfo.applicationconfiguration.kanbanconfig.model.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;
/**
 * @author 作者 : cgc
 * @version 创建时间：2022年11月15日 下午4:01:56
 * @description
 */
public class HeadUser {
	
	@Column(name = "LOGIN_NAME")
	@JsonProperty("loginName")
	private String loginName;
	
	@Column(name = "NAME")
	@JsonProperty("name")
	private String name;
	


	public String getLoginName() {
		return loginName;
	}

	public void setLoginName(String loginName) {
		this.loginName = loginName;
	}
	
	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}
}

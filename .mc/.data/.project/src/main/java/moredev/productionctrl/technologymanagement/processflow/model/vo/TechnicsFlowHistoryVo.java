package moredev.productionctrl.technologymanagement.processflow.model.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;

/**
 * @Description:TODO
 * @version 1.0
 * @author hqj
 * @date 2023年2月6日 上午10:24:35
 */
public class TechnicsFlowHistoryVo {
	/**
	 * 修改用户
	 */
	@Column(name = "USER_NAME")
	@JsonProperty("userName")
	private String userName;
	/**
	 * 修改时间
	 */
	@Column(name = "EDIT_TIME")
	@JsonProperty("editTime")
	private String editTime;
	/**
	 * 数据主键
	 */
	@Column(name = "ID")
	@JsonProperty("id")
	private String id;

	public String getUserName() {
		return userName;
	}

	public void setUserName(String userName) {
		this.userName = userName;
	}

	public String getEditTime() {
		return editTime;
	}

	public void setEditTime(String editTime) {
		this.editTime = editTime;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

}


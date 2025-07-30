package moredev.dockmanagement.baseinfo.model.vo;

/**
 * @Description: 微信连接相关参数信息
 * @version 1.0
 * @author hqj
 * @date 2023年12月19日 下午4:31:17
 */
public class WeChatRequestVo {

	private String appId;
	private String secret;
	private String state;

	public String getState() {
		return state;
	}

	public void setState(String state) {
		this.state = state;
	}

	public String getAppId() {
		return appId;
	}

	public void setAppId(String appId) {
		this.appId = appId;
	}

	public String getSecret() {
		return secret;
	}

	public void setSecret(String secret) {
		this.secret = secret;
	}

}


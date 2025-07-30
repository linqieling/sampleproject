package moredev.systemmodel.datacollection.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;

import java.util.Date;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：DMPIP信息模型
* @author wzy
* 2023-03-10
*/
@BussVirtualTable
public class ViewDmpIpReference   {

	/**
	* ID
	*/
	@BussVirtualColumn(alias = "ID")
	@JsonProperty("id")
	private String id;
	/**
	* DMP服务ID
	*/
	@BussVirtualColumn(alias = "DMP_ID")
	@JsonProperty("dmpId")
	private String dmpId;
	/**
	* IP地址
	*/
	@BussVirtualColumn(alias = "IP")
	@JsonProperty("ip")
	private String ip;
	/**
	* 服务可用端口(多个端口用逗号隔开，TCP:15553,HTTP:19991,HTTP:19992,)
	*/
	@BussVirtualColumn(alias = "PORT")
	@JsonProperty("port")
	private String port;
	/**
	* DMP服务端口
	*/
	@BussVirtualColumn(alias = "SERVICE_PORT")
	@JsonProperty("servicePort")
	private String servicePort;
	/**
	* 最后在线时间
	*/
	@BussVirtualColumn(alias = "LAST_ONLINE")
	@JsonProperty("lastOnline")
	private Date lastOnline;

	public String getId() {
		return this.id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getDmpId() {
		return this.dmpId;
	}

	public void setDmpId(String dmpId) {
		this.dmpId = dmpId;
	}

	public String getIp() {
		return this.ip;
	}

	public void setIp(String ip) {
		this.ip = ip;
	}

	public String getPort() {
		return this.port;
	}

	public void setPort(String port) {
		this.port = port;
	}

	public String getServicePort() {
		return this.servicePort;
	}

	public void setServicePort(String servicePort) {
		this.servicePort = servicePort;
	}

	public Date getLastOnline() {
		return this.lastOnline;
	}

	public void setLastOnline(Date lastOnline) {
		this.lastOnline = lastOnline;
	}


}
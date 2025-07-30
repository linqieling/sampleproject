package moredev.baseinfo.configurationcenter.warehouse.warehouseinformation.model.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;
import com.more.fw.api.orm.annotation.Table;

/**
 * @Description: 仓库建模数据业务类
 * @version 1.0
 * @author hqj
 * @date 2022年12月16日 下午5:27:17
 */
@Table("T_WMS_AREA")
public class WmsAreaVo {
	/**
	 * 主键
	 */
	@Column(name = "ID", pk = true)
	@JsonProperty("id")
	private String id;

	/**
	 * 名称
	 */
	@Column(name = "AREA_NAME")
	@JsonProperty("areaName")
	private String areaName;
	/**
	 * 编码
	 */
	@Column(name = "AREA_SN")
	@JsonProperty("areaSn")
	private String areaSn;

	/**
	 * 类别
	 */
	@Column(name = "AREA_TYPE")
	@JsonProperty("areaType")
	private String areaType;

	/**
	 * 货架服务IP
	 */
	@Column(name = "SHELF_IP")
	@JsonProperty("shelfIp")
	private String shelfIp;

//	/**
//	 * 货架硬体编码
//	 */
//	@Column(name = "SHELF_SN")
//	@JsonProperty("shelfSn")
//	private String shelfSn;

	/**
	 * 货架类别
	 */
	@Column(name = "STORAGE_TYPE")
	@JsonProperty("storageType")
	private String storageType;

	/**
	 * 仓库类型
	 */
	@Column(name = "WAREHOUSE_TYPE")
	@JsonProperty("warehouseType")
	private String warehouseType;
	/**
	 * 上级ID
	 */
	@Column(name = "SUPERIOR_ID")
	@JsonProperty("superiorId")
	private String superiorId;

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getAreaName() {
		return areaName;
	}

	public void setAreaName(String areaName) {
		this.areaName = areaName;
	}

	public String getAreaSn() {
		return areaSn;
	}

	public void setAreaSn(String areaSn) {
		this.areaSn = areaSn;
	}

	public String getAreaType() {
		return areaType;
	}

	public void setAreaType(String areaType) {
		this.areaType = areaType;
	}

	public String getShelfIp() {
		return shelfIp;
	}

	public void setShelfIp(String shelfIp) {
		this.shelfIp = shelfIp;
	}

	public String getStorageType() {
		return storageType;
	}

	public void setStorageType(String storageType) {
		this.storageType = storageType;
	}

	public String getWarehouseType() {
		return warehouseType;
	}

	public void setWarehouseType(String warehouseType) {
		this.warehouseType = warehouseType;
	}

	public String getSuperiorId() {
		return superiorId;
	}

	public void setSuperiorId(String superiorId) {
		this.superiorId = superiorId;
	}

	public WmsAreaVo getParent() {
		return parent;
	}

	public void setParent(WmsAreaVo parent) {
		this.parent = parent;
	}

	private WmsAreaVo parent;
}


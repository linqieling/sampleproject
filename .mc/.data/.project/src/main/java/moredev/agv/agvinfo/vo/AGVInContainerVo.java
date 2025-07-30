package moredev.agv.agvinfo.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;

import java.math.BigDecimal;

/**
 * 入库配送Vo
 */
public class AGVInContainerVo {
    // T_AGV_CONTAINER 主键
    @Column(name = "ID")
    @JsonProperty("id")
    private String id;

    // 容器SN
    @Column(name = "CONTAINER_SN")
    @JsonProperty("containerSn")
    private String containerSn;

    // 容器料号
    @Column(name = "ITEM_CODE")
    @JsonProperty("itemCode")
    private String itemCode;

    // 容器料号名称
    @Column(name = "ITEM_NAME")
    @JsonProperty("itemName")
    private String itemName;

    // 容器料号规格
    @Column(name = "ITEM_SPEC")
    @JsonProperty("itemSpec")
    private String itemSpec;

    // 容量
    @Column(name = "VOLUME")
    @JsonProperty("volume")
    private BigDecimal volume;

    // 配送库位
    @Column(name = "TO_STORAGE_NAME")
    @JsonProperty("toStorageName")
    private String toStorageName;

    // 组织机构
    @Column(name = "DATA_AUTH")
    @JsonProperty("dataAuth")
    private String dataAuth;

    // 配送库位ID
    @Column(name = "WH_ID")
    @JsonProperty("whId")
    private String whId;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getContainerSn() {
        return containerSn;
    }

    public void setContainerSn(String containerSn) {
        this.containerSn = containerSn;
    }

    public String getItemCode() {
        return itemCode;
    }

    public void setItemCode(String itemCode) {
        this.itemCode = itemCode;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public String getItemSpec() {
        return itemSpec;
    }

    public void setItemSpec(String itemSpec) {
        this.itemSpec = itemSpec;
    }

    public BigDecimal getVolume() {
        return volume;
    }

    public void setVolume(BigDecimal volume) {
        this.volume = volume;
    }

    public String getToStorageName() {
        return toStorageName;
    }

    public void setToStorageName(String toStorageName) {
        this.toStorageName = toStorageName;
    }

    public String getDataAuth() {
        return dataAuth;
    }

    public void setDataAuth(String dataAuth) {
        this.dataAuth = dataAuth;
    }

    public String getWhId() {
        return whId;
    }

    public void setWhId(String whId) {
        this.whId = whId;
    }
}

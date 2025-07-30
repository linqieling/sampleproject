package moredev.agv.agvinfo.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;

import java.math.BigDecimal;

/**
 * AGV容器出库前端所需数据
 */
public class AGVContainerOutVo {
    // 容器SN
    @Column(name = "SN")
    @JsonProperty("sn")
    private String sn;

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

    // 库位
    @Column(name = "STORAGE_NAME")
    @JsonProperty("storageName")
    private String storageName;

    public String getSn() {
        return sn;
    }

    public void setSn(String sn) {
        this.sn = sn;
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

    public String getStorageName() {
        return storageName;
    }

    public void setStorageName(String storageName) {
        this.storageName = storageName;
    }
}

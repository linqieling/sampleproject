package moredev.agv.agvinfo.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;

import java.math.BigDecimal;

/**
 * 查询分库库位优先级自定义对象VO
 */
public class AGVContainerBaseVo {
    // 优先级类型 2-第一优先级 1-次优先级
    @Column(name = "STORAGE_TYPE")
    @JsonProperty("storageType")
    private String storageType;

    // 仓库ID
    @Column(name = "WH_ID")
    @JsonProperty("whId")
    private String whId;

    // 仓库名称
    @Column(name = "STORAGE_NAME")
    @JsonProperty("storageName")
    private String storageName;

    // 容量
    @Column(name = "STORAGE_CAPACITY")
    @JsonProperty("storageCapacity")
    private String storageCapacity;

    // 已使用数量
    @Column(name = "USAGE_NUM")
    @JsonProperty("usageNum")
    private String usageNum;

    public String getStorageType() {
        return storageType;
    }

    public void setStorageType(String storageType) {
        this.storageType = storageType;
    }

    public String getWhId() {
        return whId;
    }

    public void setWhId(String whId) {
        this.whId = whId;
    }

    public String getStorageName() {
        return storageName;
    }

    public void setStorageName(String storageName) {
        this.storageName = storageName;
    }

    public String getStorageCapacity() {
        return storageCapacity;
    }

    public void setStorageCapacity(String storageCapacity) {
        this.storageCapacity = storageCapacity;
    }

    public String getUsageNum() {
        return usageNum;
    }

    public void setUsageNum(String usageNum) {
        this.usageNum = usageNum;
    }
}

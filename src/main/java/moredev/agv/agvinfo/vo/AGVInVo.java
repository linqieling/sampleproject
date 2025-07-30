package moredev.agv.agvinfo.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;

import java.math.BigDecimal;

/**
 * 入库配送Vo
 */
public class AGVInVo {
    // T_WMS_STOCK_INFO 主键
    @Column(name = "ID")
    @JsonProperty("id")
    private String id;

    // 物料SN
    @Column(name = "ITEM_SN")
    @JsonProperty("itemSn")
    private String itemSn;

    // 物料数量
    @Column(name = "ITEM_QTY")
    @JsonProperty("itemQty")
    private BigDecimal itemQty;

    // 物料批次
    @Column(name = "ITEM_LOT")
    @JsonProperty("itemLot")
    private String itemLot;

    // 容器ID
    @Column(name = "AGV_CONTAINER_ID")
    @JsonProperty("agvContainerId")
    private String agvContainerId;

    // 组织机构ID
    @Column(name = "DATA_AUTH")
    @JsonProperty("dataAuth")
    private String dataAuth;

    // 物料料号
    @Column(name = "ITEM_CODE")
    @JsonProperty("itemCode")
    private String itemCode;

    // 单据号
    @Column(name = "DOC_NO")
    @JsonProperty("docNo")
    private String docNo;

    // 单据类型
    @Column(name = "TYPE_NAME")
    @JsonProperty("typeName")
    private String typeName;

    // 仓库名称
    @Column(name = "WH_NAME")
    @JsonProperty("whName")
    private String whName;

    // 库区名称
    @Column(name = "DISTRICT_NAME")
    @JsonProperty("districtName")
    private String districtName;

    // 库位名称
    @Column(name = "STORAGE_NAME")
    @JsonProperty("storageName")
    private String storageName;

    // 关联单号
    @Column(name = "CONNECT_DOC")
    @JsonProperty("connectDoc")
    private String connectDoc;

    // 配送库位ID
    @Column(name = "TO_AGV_STORAGE_ID")
    @JsonProperty("toAgvStorageId")
    private String toAgvStorageId;

    // 配送库位名称
    @Column(name = "TO_AGV_STORAGE_NAME")
    @JsonProperty("toAgvStorageName")
    private String toAgvStorageName;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getItemSn() {
        return itemSn;
    }

    public void setItemSn(String itemSn) {
        this.itemSn = itemSn;
    }

    public BigDecimal getItemQty() {
        return itemQty;
    }

    public void setItemQty(BigDecimal itemQty) {
        this.itemQty = itemQty;
    }

    public String getItemLot() {
        return itemLot;
    }

    public void setItemLot(String itemLot) {
        this.itemLot = itemLot;
    }

    public String getAgvContainerId() {
        return agvContainerId;
    }

    public void setAgvContainerId(String agvContainerId) {
        this.agvContainerId = agvContainerId;
    }

    public String getDataAuth() {
        return dataAuth;
    }

    public void setDataAuth(String dataAuth) {
        this.dataAuth = dataAuth;
    }

    public String getItemCode() {
        return itemCode;
    }

    public void setItemCode(String itemCode) {
        this.itemCode = itemCode;
    }

    public String getDocNo() {
        return docNo;
    }

    public void setDocNo(String docNo) {
        this.docNo = docNo;
    }

    public String getTypeName() {
        return typeName;
    }

    public void setTypeName(String typeName) {
        this.typeName = typeName;
    }

    public String getWhName() {
        return whName;
    }

    public void setWhName(String whName) {
        this.whName = whName;
    }

    public String getDistrictName() {
        return districtName;
    }

    public void setDistrictName(String districtName) {
        this.districtName = districtName;
    }

    public String getStorageName() {
        return storageName;
    }

    public void setStorageName(String storageName) {
        this.storageName = storageName;
    }

    public String getConnectDoc() {
        return connectDoc;
    }

    public void setConnectDoc(String connectDoc) {
        this.connectDoc = connectDoc;
    }

    public String getToAgvStorageId() {
        return toAgvStorageId;
    }

    public void setToAgvStorageId(String toAgvStorageId) {
        this.toAgvStorageId = toAgvStorageId;
    }

    public String getToAgvStorageName() {
        return toAgvStorageName;
    }

    public void setToAgvStorageName(String toAgvStorageName) {
        this.toAgvStorageName = toAgvStorageName;
    }
}

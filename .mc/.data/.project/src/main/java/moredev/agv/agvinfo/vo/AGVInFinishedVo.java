package moredev.agv.agvinfo.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;

import java.math.BigDecimal;

/**
 * 完工入库配送Vo
 */
public class AGVInFinishedVo {
    // T_WIP_TRACKING 主键
    @Column(name = "ID")
    @JsonProperty("id")
    private String id;

    // 产品SN
    @Column(name = "PRO_SN")
    @JsonProperty("proSn")
    private String proSn;

    // 产品料号
    @Column(name = "MODEL_CODE")
    @JsonProperty("modelCode")
    private String modelCode;

    // 产品数量
    @Column(name = "PRO_QTY")
    @JsonProperty("proQty")
    private BigDecimal proQty;

    // 制令单号
    @Column(name = "MO_NUMBER")
    @JsonProperty("moNumber")
    private String moNumber;

    // 工作中心
    @Column(name = "WORK_STATIONSN")
    @JsonProperty("workStationsn")
    private String workStationsn;

    // 产品批次
    @Column(name = "PRO_LOT")
    @JsonProperty("proLot")
    private String proLot;

    // 组织机构
    @Column(name = "DATA_AUTH")
    @JsonProperty("dataAuth")
    private String dataAuth;

    // 配送库位ID
    @Column(name = "TO_AGV_WH_ID")
    @JsonProperty("toAgvWhId")
    private String toAgvWhId;

    // 配送库位名称
    @Column(name = "TO_AGV_WH_NAME")
    @JsonProperty("toAgvWhName")
    private String toAgvWhName;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getProSn() {
        return proSn;
    }

    public void setProSn(String proSn) {
        this.proSn = proSn;
    }

    public String getModelCode() {
        return modelCode;
    }

    public void setModelCode(String modelCode) {
        this.modelCode = modelCode;
    }

    public BigDecimal getProQty() {
        return proQty;
    }

    public void setProQty(BigDecimal proQty) {
        this.proQty = proQty;
    }

    public String getMoNumber() {
        return moNumber;
    }

    public void setMoNumber(String moNumber) {
        this.moNumber = moNumber;
    }

    public String getWorkStationsn() {
        return workStationsn;
    }

    public void setWorkStationsn(String workStationsn) {
        this.workStationsn = workStationsn;
    }

    public String getProLot() {
        return proLot;
    }

    public void setProLot(String proLot) {
        this.proLot = proLot;
    }

    public String getDataAuth() {
        return dataAuth;
    }

    public void setDataAuth(String dataAuth) {
        this.dataAuth = dataAuth;
    }

    public String getToAgvWhId() {
        return toAgvWhId;
    }

    public void setToAgvWhId(String toAgvWhId) {
        this.toAgvWhId = toAgvWhId;
    }

    public String getToAgvWhName() {
        return toAgvWhName;
    }

    public void setToAgvWhName(String toAgvWhName) {
        this.toAgvWhName = toAgvWhName;
    }
}

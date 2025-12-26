package moredev.mesinfo.productionplan.productiontasks.model.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;

import java.util.Date;
import java.util.List;

/**
 * 配置信息
 */
public class LedInfoVO {
    /**
     * 工单号
     */
    @Column(name = "PROJECT_NO")
    @JsonProperty("projectNo")
    private String projectNo;

    /**
     * 物料料号
     */
    @Column(name = "ITEM_CODE")
    @JsonProperty("itemCode")
    private String itemCode;

    /**
     * 仓库
     */
    @Column(name = "WH_CODE")
    @JsonProperty("whCode")
    private String whCode;

    /**
     * 库存数量
     */
    @Column(name = "WSI_ITEM_NUM")
    @JsonProperty("wsiItemNum")
    private String wsiItemNum;

    /**
     * 单个用量
     */
    @Column(name = "ITEM_QTY")
    @JsonProperty("itemQty")
    private String itemQty;

    /**
     * 需求套数
     */
    @Column(name = "PLAN_QTY")
    @JsonProperty("planQty")
    private String planQty;

    /**
     * 需求用量
     */
    @Column(name = "NEED_NUM")
    @JsonProperty("needNum")
    private String needNum;

    /**
     * 可锁定数量
     */
    @Column(name = "G_NUM")
    @JsonProperty("gNum")
    private String gNum;

    /**
     * 齐套套数
     */
    @Column(name = "COMPLETE_NUM")
    @JsonProperty("completeNum")
    private String completeNum;

    /**
     * 物料名称
     */
    @Column(name = "ITEM_NAME")
    @JsonProperty("itemName")
    private String itemName;

    /**
     * 物料规格
     */
    @Column(name = "ITEM_SPEC")
    @JsonProperty("itemSpec")
    private String itemSpec;

    /**
     * 仓库id
     */
    @Column(name = "WH_ID")
    @JsonProperty("whId")
    private String whId;

    /**
     * 实际开工时间
     */
    @Column(name = "ACTUAL_START_TIME")
    @JsonProperty("actualStartTime")
    private Date actualStartTime;

    /**
     * bin
     */
    @Column(name = "BIN")
    @JsonProperty("bin")
    private String bin;

    /**
     * LED齐套状态
     */
    @Column(name = "LED_COMPLETE_STATUS")
    @JsonProperty("ledCompleteStatus")
    private String ledCompleteStatus;

    /**
     * 电阻齐套状态
     */
    @Column(name = "RESISTANCE_COMPLETE_STATUS")
    @JsonProperty("resistanceCompleteStatus")
    private String resistanceCompleteStatus;

    /**
     * 物料ID
     */
    @Column(name = "ITEM_CODE_ID")
    @JsonProperty("itemCodeId")
    private String itemCodeId;

    /**
     * 位号
     */
    @Column(name = "POSITION_NUM")
    @JsonProperty("positionNum")
    private String positionNum;

    /**
     * 电阻位号 逗号拼接
     */
    @Column(name = "POSITION_NUM_LIST")
    @JsonProperty("positionNumList")
    private String positionNumList;

    /**
     * 电阻信息
     */
    private List<ResistanceInfoVO> resistanceInfoVOList;

    public String getProjectNo() {
        return projectNo;
    }

    public void setProjectNo(String projectNo) {
        this.projectNo = projectNo;
    }

    public String getItemCode() {
        return itemCode;
    }

    public void setItemCode(String itemCode) {
        this.itemCode = itemCode;
    }

    public String getWhCode() {
        return whCode;
    }

    public void setWhCode(String whCode) {
        this.whCode = whCode;
    }

    public String getWsiItemNum() {
        return wsiItemNum;
    }

    public void setWsiItemNum(String wsiItemNum) {
        this.wsiItemNum = wsiItemNum;
    }

    public String getItemQty() {
        return itemQty;
    }

    public void setItemQty(String itemQty) {
        this.itemQty = itemQty;
    }

    public String getPlanQty() {
        return planQty;
    }

    public void setPlanQty(String planQty) {
        this.planQty = planQty;
    }

    public String getNeedNum() {
        return needNum;
    }

    public void setNeedNum(String needNum) {
        this.needNum = needNum;
    }

    public String getgNum() {
        return gNum;
    }

    public void setgNum(String gNum) {
        this.gNum = gNum;
    }

    public String getCompleteNum() {
        return completeNum;
    }

    public void setCompleteNum(String completeNum) {
        this.completeNum = completeNum;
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

    public String getWhId() {
        return whId;
    }

    public void setWhId(String whId) {
        this.whId = whId;
    }

    public Date getActualStartTime() {
        return actualStartTime;
    }

    public void setActualStartTime(Date actualStartTime) {
        this.actualStartTime = actualStartTime;
    }

    public String getBin() {
        return bin;
    }

    public void setBin(String bin) {
        this.bin = bin;
    }

    public String getLedCompleteStatus() {
        return ledCompleteStatus;
    }

    public void setLedCompleteStatus(String ledCompleteStatus) {
        this.ledCompleteStatus = ledCompleteStatus;
    }

    public String getResistanceCompleteStatus() {
        return resistanceCompleteStatus;
    }

    public void setResistanceCompleteStatus(String resistanceCompleteStatus) {
        this.resistanceCompleteStatus = resistanceCompleteStatus;
    }

    public String getItemCodeId() {
        return itemCodeId;
    }

    public void setItemCodeId(String itemCodeId) {
        this.itemCodeId = itemCodeId;
    }

    public List<ResistanceInfoVO> getResistanceInfoVOList() {
        return resistanceInfoVOList;
    }

    public void setResistanceInfoVOList(List<ResistanceInfoVO> resistanceInfoVOList) {
        this.resistanceInfoVOList = resistanceInfoVOList;
    }

    public String getPositionNum() {
        return positionNum;
    }

    public void setPositionNum(String positionNum) {
        this.positionNum = positionNum;
    }

    public String getPositionNumList() {
        return positionNumList;
    }

    public void setPositionNumList(String positionNumList) {
        this.positionNumList = positionNumList;
    }
}

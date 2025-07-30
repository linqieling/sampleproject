package moredev.agv.agvinfo.dto;

/**
 * WCS出库接口请求参数Dto
 */
public class AgvForWCSManualSchedulingDto extends AgvForWCSBaseDto{
    // 终点（库位）
    String TO;
    // 物料条码（物料SN或容器SN）
    String ITEM_SN;
    // 127/或为空；优先级，127最大，优先配送
    String PRIORITY;
    // 同样组合编号，优先同一个CTU配送 同一组号，优先分配同一个AGV配送
    String GROUPID;

    public AgvForWCSManualSchedulingDto() {
        super();
        // 出库
        this.DIRECTION = "Out";
    }

    public String getTO() {
        return TO;
    }

    public void setTO(String TO) {
        this.TO = TO;
    }

    public String getITEM_SN() {
        return ITEM_SN;
    }

    public void setITEM_SN(String ITEM_SN) {
        this.ITEM_SN = ITEM_SN;
    }

    public String getPRIORITY() {
        return PRIORITY;
    }

    public void setPRIORITY(String PRIORITY) {
        this.PRIORITY = PRIORITY;
    }

    public String getGROUPID() {
        return GROUPID;
    }

    public void setGROUPID(String GROUPID) {
        this.GROUPID = GROUPID;
    }
}

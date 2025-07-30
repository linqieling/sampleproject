package moredev.agv.agvinfo.dto;

import com.more.fw.common.tools.IdKit;

/**
 * WCS基础接口请求参数Dto
 */
public class AgvForWCSBaseDto {
    // 任务编号，全局唯一
    String TASKCODE;
    // 产生任务的请求ID
    String REQUESTID;
    // 单据号
    String DOC_NUM;
    // 任务类型，取值依项目而变化
    String TASKTYPE;
    // 起点（配送起点）
    String FROM;
    // 容器类型（料号）
    String TYPE;
    // In:入库 Out:出库  Other：其他
    String DIRECTION;

    public AgvForWCSBaseDto() {
        // TODO 是否通过Dto进行生成?
        this.TASKCODE = IdKit.fastSimpleUUID();
    }

    public String getTASKCODE() {
        return TASKCODE;
    }

    public void setTASKCODE(String TASKCODE) {
        this.TASKCODE = TASKCODE;
    }

    public String getREQUESTID() {
        return REQUESTID;
    }

    public void setREQUESTID(String REQUESTID) {
        this.REQUESTID = REQUESTID;
    }

    public String getDOC_NUM() {
        return DOC_NUM;
    }

    public void setDOC_NUM(String DOC_NUM) {
        this.DOC_NUM = DOC_NUM;
    }

    public String getTASKTYPE() {
        return TASKTYPE;
    }

    public void setTASKTYPE(String TASKTYPE) {
        this.TASKTYPE = TASKTYPE;
    }

    public String getFROM() {
        return FROM;
    }

    public void setFROM(String FROM) {
        this.FROM = FROM;
    }

    public String getTYPE() {
        return TYPE;
    }

    public void setTYPE(String TYPE) {
        this.TYPE = TYPE;
    }

    public String getDIRECTION() {
        return DIRECTION;
    }

    public void setDIRECTION(String DIRECTION) {
        this.DIRECTION = DIRECTION;
    }
}

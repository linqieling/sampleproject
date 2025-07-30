package moredev.productionctrl.technology.materialconfiguration.util.datatable;

import com.more.fw.common.tools.StrKit;

import java.util.ArrayList;
import java.util.List;

/**
 *
 * @Title 料站表明细属性
 * @description
 * @ClassName Feeder
 * @author msad013
 * @version 1.0 developer 2017-7-12 created
 * @see Feeder
 * @since 2017-7-12
 * @Copyright: Copyright (c) 2017
 * @Company: morelean
 */
public class Feeder {

    /**
     * PU+Side
     */
    private String key;

    /**
     * 机器
     */
    private String machine;

    /**
     * Table
     */
    private String table;

    /**
     * 料站
     */
    private String slot;

    /**
     * 通道
     */
    private String subSlot;

    /**
     * 料号
     */
    private String partCode;

    /**
     * 供料器尺寸
     */
    private String sizeDesc;

    /**
     * 数量
     */
    private int chipsCount;

    // <summary>
    // 位号以逗号隔开
    // </summary>
    /*
     * public String ChipValues { get { return string.Join(",", Chips.ToArray()); }
     * }
     */

    /**
     * 点位列表
     */
    private List<String> chips;

    // /// <summary>
    // /// 是否跳过
    //
    // public bool IsSkip { get; set; }

    /**
     * 拼装数
     */
    private String circuit;

    /**
     * FEDDER规格
     */
    private String feederSpec;

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getMachine() {
        return machine;
    }

    public void setMachine(String machine) {
        this.machine = machine;
    }

    public String getTable() {
        return table;
    }

    public void setTable(String table) {
        this.table = table;
    }

    public String getSlot() {
        return slot;
    }

    public void setSlot(String slot) {
        this.slot = slot;
    }

    public String getSubSlot() {
        return subSlot;
    }

    public void setSubSlot(String subSlot) {
        this.subSlot = subSlot;
    }

    public String getPartCode() {
        return partCode;
    }

    public void setPartCode(String partCode) {
        this.partCode = partCode;
    }

    public String getSizeDesc() {
        return sizeDesc;
    }

    public void setSizeDesc(String sizeDesc) {
        this.sizeDesc = sizeDesc;
    }

    public int getChipsCount() {
        return chipsCount;
    }

    public void setChipsCount(int chipsCount) {
        this.chipsCount = chipsCount;
    }

    public List<String> getChips() {
        return chips;
    }

    public void setChips(List<String> chips) {
        this.chips = chips;
    }

    public String getCircuit() {
        return circuit;
    }

    public void setCircuit(String circuit) {
        this.circuit = circuit;
    }

    public String getFeederSpec() {
        return feederSpec;
    }

    public void setFeederSpec(String feederSpec) {
        this.feederSpec = feederSpec;
    }

    public Feeder() {
        this.key = StrKit.EMPTY;
        this.table = StrKit.EMPTY;
        this.slot = StrKit.EMPTY;
        this.subSlot = StrKit.EMPTY;
        this.partCode = StrKit.EMPTY;
        this.sizeDesc = StrKit.EMPTY;
        this.chips = new ArrayList<String>();
        this.circuit = StrKit.EMPTY;
        this.feederSpec = StrKit.EMPTY;
    }

}

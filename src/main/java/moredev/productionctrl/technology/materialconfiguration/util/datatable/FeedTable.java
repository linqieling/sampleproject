package moredev.productionctrl.technology.materialconfiguration.util.datatable;

/*
 * @File FeedTable.java
 * @Package com.more.fw.insu.elec.smt.smtpp.feedTables.Models
 * @Copyinght Copyright (c) 2017
 * @Company morelean
 * @author msad013
 * @date 2017-6-26 下午3:34:37
 * @version V1.0
 */

import com.more.fw.common.tools.StrKit;

import java.util.ArrayList;
import java.util.List;

public class FeedTable
{
    /**
     * 刮刀长度，NPM和CM抓取
     */
    private String  scraperLength ;


    /**
     * 轨道0为单轨,大于0为双轨（NPM）
     */
    private int lane ;


    /**
     * 程序名
     */
    private String lot;


    /**
     * <summary>
     站位列表
     </summary>
     */
    private List<Feeder> feeders;


    /**
     * 拼版数
     */
    private String circuit ;

    /**
     * 跳过信息
     */
    private List<String> skipMessage;

    public FeedTable()
    {
        scraperLength = StrKit.EMPTY;
        lane = 0;
        lot = StrKit.EMPTY;
        feeders = new ArrayList<Feeder>();
        skipMessage = new ArrayList<String>();
    }

    public String getScraperLength()
    {
        return scraperLength;
    }

    public void setScraperLength(String scraperLength)
    {
        this.scraperLength = scraperLength;
    }

    public int getLane()
    {
        return lane;
    }

    public void setLane(int lane)
    {
        this.lane = lane;
    }

    public String getLot()
    {
        return lot;
    }

    public void setLot(String lot)
    {
        this.lot = lot;
    }

    public List<Feeder> getFeeders()
    {
        return feeders;
    }

    public void setFeeders(List<Feeder> feeders)
    {
        this.feeders = feeders;
    }

    public String getCircuit()
    {
        return circuit;
    }

    public void setCircuit(String circuit)
    {
        this.circuit = circuit;
    }

    public List<String> getSkipMessage()
    {
        return skipMessage;
    }

    public void setSkipMessage(List<String> skipMessage)
    {
        this.skipMessage = skipMessage;
    }


}

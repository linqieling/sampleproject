package moredev.productionctrl.technology.materialconfiguration.util.datatable;

/*
 * @File ResultInfo.java
 * @Package com.more.fw.insu.elec.smt.smtpp.feedTables.models
 * @Copyinght Copyright (c) 2017
 * @Company morelean
 * @author msad013
 * @date 2017-7-12 上午9:34:41
 * @version V1.0
 */

import com.more.fw.common.tools.StrKit;

import java.util.ArrayList;
import java.util.List;

public class ResultInfo {
    private String res ;
    private List<FeedTable> feedTables;
    public OperateMode Mode;
    public String getRes()
    {
        return res;
    }
    public void setRes(String res)
    {
        this.res = res;
    }
    public List<FeedTable> getFeedTables()
    {
        return feedTables;
    }
    public void setFeedTables(List<FeedTable> feedTables)
    {
        this.feedTables = feedTables;
    }

    public ResultInfo()
    {
        this.res = StrKit.EMPTY;
        this.feedTables = new ArrayList<FeedTable>();
    }
    public OperateMode getMode()
    {
        return Mode;
    }
    public void setMode(OperateMode mode)
    {
        Mode = mode;
    }



}


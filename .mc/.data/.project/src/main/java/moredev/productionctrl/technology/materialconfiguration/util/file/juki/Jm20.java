package moredev.productionctrl.technology.materialconfiguration.util.file.juki;

import com.more.fw.common.tools.StrKit;
import moredev.productionctrl.technology.materialconfiguration.util.datatable.CommPub;
import moredev.productionctrl.technology.materialconfiguration.util.datatable.FeedTable;
import moredev.productionctrl.technology.materialconfiguration.util.datatable.Feeder;
import moredev.productionctrl.technology.materialconfiguration.util.datatable.ResultInfo;
import org.springframework.web.multipart.MultipartFile;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 *
 * @Title JUKI系列 FX-3R
 * @description  FX-3R 机型可以用 JM20 机型的解析程序来解析
 * @ClassName Jm20
 * @author msad013
 * @version 1.0 developer 2017-9-4 created
 * @see Jm20
 * @since 2017-9-4
 * @Copyright: Copyright (c) 2017
 * @Company: morelean
 */
public class Jm20 {
    public static ResultInfo anylizeResult(MultipartFile file)
    {
        ResultInfo info = new ResultInfo();

        FeedTable table = anylize(file, info);
        if (table != null)
        {
            info.getFeedTables().add(table);
        }
        return info;
    }

    public static FeedTable anylize(MultipartFile file, ResultInfo resinfo)
    {
        FeedTable feedTable = new FeedTable();

        List<FeederItem> resList = new XmlParser().parseXmlDoc(file);
        if(resList==null||resList.isEmpty()){
            resinfo.setRes("NG:" + "解析的文件格式不正确");
            return null;
        }
        Collections.sort(resList, new Comparator<FeederItem>()
        {
            @Override
            public int compare(FeederItem feederItem1, FeederItem feederItem2)
            {
                String table1 = tableIdOf(feederItem1.getTable());
                String table2 = tableIdOf(feederItem2.getTable());
                int i = table1.compareTo(table2);
                if (i == 0)
                {
                    int stationNo1 = feederItem1.getStationNo();
                    int stationNo2 = feederItem2.getStationNo();
                    return stationNo1 > stationNo2 ? 1 : -1;
                }
                return i;

            }

        });
        String key=null;
        Feeder feeder=null;
        String location=null;
        for (FeederItem feederItem : resList)
        {
            key = feederItem.getTable() + feederItem.getStationNo();
            // info.Feeders.contains(o)
            feeder = CommPub.containKey(feedTable.getFeeders(), key);
            if (feeder == null)
            {
                feeder=new Feeder();
                feeder.setKey(feederItem.getTable() + feederItem.getStationNo());
                feeder.setTable(tableIdOf(feederItem.getTable()));
                feeder.setSlot(StrKit.toString(feederItem.getStationNo()));
                if ("Tray".equals(feederItem.getType()))
                {
                    feeder.setSlot("T" + feeder.getSlot());
                }
                feeder.setSubSlot("A");
                feeder.setPartCode(feederItem.getComponentName());
                feeder.setSizeDesc(feederItem.getType());
                feeder.setMachine("JM20");
                feedTable.getFeeders().add(feeder);
            }
            location = feederItem.getLocation();
            if (location!=null&&location.indexOf('.') > 0)
            {
                location = location.substring(0, location.indexOf('.'));
            }

            feeder.getChips().add(location);


        }

        return feedTable;
    }

    private static String tableIdOf(String tableValue)
    {
        if ("LEFTFRONT".equals(tableValue))
        {
            return "1";
        }
        if ("LEFTREAR".equals(tableValue))
        {
            return "2";
        }
        if ("RIGHTFRONT".equals(tableValue))
        {
            return "3";
        }
        if ("RIGHTREAR".equals(tableValue))
        {
            return "4";
        }

        return StrKit.isBlank(tableValue) ? "5" : tableValue;

    }

}
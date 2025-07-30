package moredev.productionctrl.technology.materialconfiguration.util.file.panasonic;

import com.more.fw.api.result.Result;
import com.more.fw.common.tools.NumberKit;
import com.more.fw.common.tools.StrKit;
import moredev.productionctrl.technology.materialconfiguration.util.datatable.*;
import moredev.productionctrl.technology.materialconfiguration.util.filereader.PanasonicFileReader;

import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/*
 * @File CMSeries.java
 * @Package com.more.fw.insu.elec.smt.smtpp.feedTables.panasonic
 * @Copyinght Copyright (c) 2017
 * @Company morelean
 * @author msad013
 * @date 2017-7-12 上午9:29:33
 * @version V1.0
 */
public class CMSeries {
    public static ResultInfo anylizeResult(MultipartFile file)
    {
        ResultInfo info = new ResultInfo();
        // String res = "";
        FeedTable table = anylize(file, info);
        if (table != null)
        {
            CommPub.sortFeeder(table);
            info.getFeedTables().add(table);
        }
        return info;
    }

    /**
     * 文件解析
     *
     * @param file
     * @param resinfo
     * @return
     */
    public static FeedTable anylize(MultipartFile file, ResultInfo resinfo)
    {
        try
        {
            PanasonicFileReader reader = new PanasonicFileReader();
            reader.LoadFile(file.getInputStream());
            // String Res = "";
            DataTable lotNames = reader.readDataTable("LotNames");
            if (lotNames == null)
            {
                resinfo.setRes("NG:" + "解析的文件格式不正确");
                return null;
            }
            FeedTable info = new FeedTable();
            DataTable blockAttribute = reader.readDataTable("BlockAttribute");
            DataTable blockData = reader.readDataTable("BlockData");
            DataTable positionData = reader.readDataTable("PositionData");
            DataTable partsData = reader.readDataTable("PartsData");
            DataTable machines = reader.readDataTable("Machines");
            DataTable stockData = reader.readDataTable("StockData");
            if (blockAttribute == null || blockData == null || positionData == null || partsData == null
                    || stockData == null)
            {
                resinfo.setRes("NG:" + "解析的文件格式不正确");
                return null;
            }
            setFeederTable(positionData, partsData, machines, stockData, info);
            // Res = "OK:" + CommMethodMc.getText("文件解析成功");
            resinfo.setRes("OK:" + "文件解析成功");
            return info;
        }
        catch (Exception e)
        {
            // TODO: handle exception
            e.printStackTrace();
        }

        return null;

    }

    /**
     * 获取料表数据
     *
     * @param positionData
     * @param partsData
     * @param machineData
     * @param stockData
     * @param info
     */
    public static void setFeederTable(DataTable positionData, DataTable partsData,
                                      DataTable machineData, DataTable stockData, FeedTable info)
    {
        if (positionData != null && !positionData.getRowsList().isEmpty())
        {
            for (Map<String, Object> mapRow : positionData.getRowsList())
            {
                String address = StrKit.toString(mapRow.get("PU"));
                String subSlot = StrKit.toString(mapRow.get("SIDE"));
                String chip = StrKit.toString(mapRow.get("C"));
                String partID = StrKit.toString(mapRow.get("PARTS"));
                // 跳过PU为0的记录
                if (StrKit.isEmpty(address) || "0".equals(address) || address == "0")
                {
                    continue;
                }
                String key = CommPub.format("{0}:{1}", address, subSlot);
                // info.Feeders.contains(o)
                Feeder feed = CommPub.containKey(info.getFeeders(), key);
                if (feed == null)
                {
                    feed = new Feeder();
                    feed.setKey(key);
                    feed.setTable(convertTable(address));
                    feed.setMachine(getMachineName(machineData, feed.getTable()));
                    feed.setSlot(convertSlot(address, feed.getMachine()));
                    feed.setSubSlot(convertSubSlot(subSlot, address));
                    feed.setPartCode(getPartCode(partsData, partID));
                    // feed.SizeDesc = GetFeederSizeCode(stockData, address, partID);
                    info.getFeeders().add(feed);
                }

                feed.getChips().add(chip);
            }
        }
    }

    private static String convertTable(String address)
    {
        if (address.length() < 4)
        {
            return StrKit.EMPTY;
        }

        return address.substring(0, address.length() - 4);
    }

    private static String getMachineName(DataTable machineData, String table)
    {
        if (machineData != null && !machineData.getRowsList().isEmpty())
        {
            List<Map<String, Object>> resultlist = CommPub.selectList(machineData.getRowsList(),
                    "HeadNo", table);
            if (resultlist != null && !resultlist.isEmpty())
            {
                return StrKit.toString(resultlist.get(0).get("MCNAME"));
            }
        }
        return StrKit.EMPTY;
    }

    /**
     * 取料站
     *
     * @param address
     * @param machine
     * @return
     */
    private static String convertSlot(String address, String machine)
    {

        if (address.length() < 4)
        {
            return StrKit.EMPTY;
        }

        String slotType = address.substring(address.length() - 4, address.length() - 3); // 倒数第4位
        String slot = address.substring(address.length() - 2);
        if (slot.startsWith("0"))
        {
            slot = slot.substring(1);
        }
        int slotTypeInt = NumberKit.toInteger(slotType);
        if (machine.startsWith("CM602"))
        {

            if (slotTypeInt > 0)
            {
                return "T" + slot;
            }
        }
        else if (machine.startsWith("DT401"))
        {
            switch (slotTypeInt)
            {
                case 1:
                    return "A" + slot;
                case 2:
                    return "B" + slot;
                case 3:
                    return "C" + slot;
                default:break;
            }
        }

        return slot;

    }

    /**
     * 通道
     *
     * @param subAdd
     * @param address
     * @return
     */
    private static String convertSubSlot(String subAdd, String address)
    {
        if (address.length() < 4)
        {
            return StrKit.EMPTY;
        }
        int subAddInt = NumberKit.toInteger(subAdd);
        String strResult = "";
        switch (subAddInt)
        {
            case 0:
                strResult = "A";
                break;
            case 1:
                if (NumberKit.toInteger(address.substring(address.length() - 4, address.length() - 3)) > 0)
                {
                    strResult = "A";
                }
                else
                {
                    strResult = "L";
                }
                break;
            case 2:
                strResult = "R";
                break;
            default:
                strResult = "A";
                break;
        }
        return strResult;
    }

    /**
     * 料号
     *
     * @param partsData
     * @param partID
     * @return
     */
    private static String getPartCode(DataTable partsData, String partID)
    {
        if (partsData != null && !partsData.getRowsList().isEmpty())
        {
            List<Map<String, Object>> resultlist = CommPub.selectList(partsData.getRowsList(), "IDNUM",
                    partID);
            if (resultlist != null && !resultlist.isEmpty())
            {
                return StrKit.toString(resultlist.get(0).get("NAME"));
            }
        }
        return StrKit.EMPTY;
    }
}

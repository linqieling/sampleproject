package moredev.productionctrl.technology.materialconfiguration.util.file.panasonic;

import com.more.fw.common.tools.NumberKit;
import com.more.fw.common.tools.StrKit;
import moredev.productionctrl.technology.materialconfiguration.util.datatable.*;
import moredev.productionctrl.technology.materialconfiguration.util.filereader.PanasonicFileReader;

import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @Title
 * @description 松下NPM
 * @ClassName NPMSeries
 * @author msad013
 * @version 1.0 developer 2017-7-14 created
 * @see NPMSeries
 * @since 2017-7-14
 * @Copyright: Copyright (c) 2017
 * @Company: morelean
 */
public class NPMSeries {
    static PanasonicFileReader reader = new PanasonicFileReader();

    public static ResultInfo anylizeResult(MultipartFile file)
    {
        ResultInfo info = new ResultInfo();
        // String res = "";

        List<FeedTable> tables = anylize(file, info);
        if (tables != null)
        {
            info.getFeedTables().addAll(tables);
        }
        return info;
    }

    public static List<FeedTable> anylize(MultipartFile file, ResultInfo resinfo)
    {
        try
        {
            reader.LoadFile(file.getInputStream());
            // String Res = "";
            DataTable lotNames = reader.readDataTable("LotNames");
            if (lotNames == null)
            {
                resinfo.setRes("NG:" + "解析的文件格式不正确");
                return null;
            }
            DataTable partsData = reader.readDataTable("PartsData");
            List<FeedTable> list = new ArrayList<FeedTable>();
            setLot(lotNames, list);
            if (list != null && !list.isEmpty())
            {

            }
            else
            {
                resinfo.setRes("NG:" + "解析的文件没有程式");
            }
            (list.get(0)).setScraperLength(reader.readString("BoardData<1>", "X"));
            for (FeedTable info : list)
            {
                if (!anylizeFeedTable(partsData, info))
                {
                    resinfo.setRes("NG:" + "解析的文件格式不正确");
                    return null;
                }
            }

            resinfo.setRes("OK:" + "文件解析成功");
            return list;
        }
        catch (Exception e)
        {
            e.printStackTrace();
            resinfo.setRes("NG:" + "解析的文件格式不正确");
        }

        return null;

    }

    private static boolean anylizeFeedTable(DataTable partsData, FeedTable info)
    {
        DataTable blockAttribute = reader.readDataTable(CommPub.format("PatternAttribute<{0}>",
                info.getLane()));
        DataTable blockData = reader.readDataTable(CommPub.format("PatternData<{0}>", info.getLane()));
        String a = CommPub.format("PatternData<{0}>", info.getLane());
        DataTable positionData = reader.readDataTable(CommPub.format("PositionData<{0}>",
                info.getLane()));
        DataTable stockData = reader.readDataTable("StockData");

        if (blockAttribute == null || blockData == null || positionData == null || partsData == null
                || stockData == null)
        {
            return false;
        }

        /*
         * SkipModule(blockAttribute, info); SkipChip(blockData, info); SkipFeeder(positionData, info);
         */
        SetFeederTable(positionData, partsData, stockData, info);
        return true;
    }

    private static void setLot(DataTable table, List<FeedTable> list)
    {
        if (table != null && !table.getRowsList().isEmpty())
        {
            for (Map mapRow : table.getRowsList())
            {
                FeedTable info = new FeedTable();
                info.setLot(StrKit.toString(mapRow.get("Lot")));
                info.setLane(NumberKit.toInteger((StrKit.toString(mapRow.get("LotNum")))));
                list.add(info);
            }

        }
    }

    public static void SetFeederTable(DataTable positionData, DataTable partsData,
                                      DataTable stockData, FeedTable info)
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
                String key = address + subSlot;
                // info.Feeders.contains(o)
                Feeder feed = CommPub.containKey(info.getFeeders(), key);
                if (feed == null)
                {
                    feed = new Feeder();
                    feed.setKey(key);
                    feed.setTable(convertTable(address));
                    feed.setMachine("NPM-D");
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

package moredev.productionctrl.technology.materialconfiguration.util.file.sanyo;

import com.more.fw.common.tools.StrKit;
import moredev.productionctrl.technology.materialconfiguration.util.datatable.*;
import moredev.productionctrl.technology.materialconfiguration.util.filereader.SanyoFileReader;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @Title Sanyo
 * @description Sanyo 三洋贴片机TCM3500
 * @ClassName TCMSeries
 * @author msad013
 * @version 1.0 developer 2017-9-12 created
 * @see TCMSeries
 * @since 2017-9-12
 * @Copyright: Copyright (c) 2017
 * @Company: morelean
 */
public class TCMSeries {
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

    private static FeedTable anylize(MultipartFile file, ResultInfo resinfo) {
        SanyoFileReader reader = new SanyoFileReader();
        try {
            reader.LoadFile(file.getInputStream());
            String core = reader.readSection(":CORE");
            if (StrKit.isEmpty(core))
            {
                resinfo.setRes("NG:" + "解析的文件格式不正确");
                return null;
            }
            FeedTable info = new FeedTable();
            setLot(core, info);
            String PLT1 = reader.readSection(":PLT1");
            String PLT2 = reader.readSection(":PLT2");

            String M_DAT01 = reader.readSection(":M-DAT01");
            // String A_DAT01 = reader.readSection(":A-DAT01");
            String M_DAT02 = reader.readSection(":M-DAT02");
            // String A_DAT02 = reader.readSection(":A-DAT02");

            List<ChipInfo> chips = new ArrayList<ChipInfo>();
            skipChip(M_DAT01, info, chips);
            skipChip(M_DAT02, info, chips);
            setFeederTable(PLT1, info, chips);
            setFeederTable(PLT2, info, chips);
            resinfo.setRes("OK:" + "文件解析成功");
            return info;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static void skipChip(String section, FeedTable info, List<ChipInfo> chips)
    {
        if (StrKit.isNotEmpty(section))
        {
            String[] lines = section.split("\n");
            // String msg = "程式中位号‘{0}’被跳过";
            for (String row : lines)
            {
                String[] items = row.trim().split(",");

                if (items.length != 15)
                {
                    continue;
                }

                if ("000".equals(items[3].trim()))
                {
                    continue;
                }

                String c = items[13].trim();
                c = CommPub.convertElRef(c);

                /*
                 * if (items[6].Trim() == "S/X") { info.SkipMessage.Add(string.Format(msg, c)); }
                 */
                ChipInfo chipInfo = new ChipInfo();
                chipInfo.setKey(items[3]);
                chipInfo.setChip(c);
                chips.add(chipInfo);
            }
        }

    }


    private static void setLot(String section, FeedTable info)
    {
        info.setLot(section.split(",")[0]);
        info.setLane(0);
    }

    /**
     *
     * 料表数据
     *
     * @param section
     * @param info
     * @param chips
     */
    private static void setFeederTable(String section, FeedTable info, List<ChipInfo> chips)
    {
        if (StrKit.isNotEmpty(section))
        {
            String[] lines = section.split("\n");
            for (String row : lines)
            {
                if (row.startsWith(":"))
                {
                    continue;
                }
                String[] items = row.trim().split(",");
                if (items.length != 5)
                {
                    continue;
                }
                if (StrKit.isEmpty(items[1].trim()))
                {
                    continue;
                }

                if ("S/X".equals(items[4].trim()))
                {
                    continue;
                }

                // Feeder feed = info.Feeders.Find(o => o.Key == items[0]);
                String key = items[0];
                Feeder feed = CommPub.containKey(info.getFeeders(), key);
                if (feed == null)
                {
                    feed = new Feeder();
                    feed.setMachine("TCM");
                    feed.setKey(key);
                    feed.setPartCode(items[1].trim());
                    feed.setSubSlot("A");
                    feed.setTable(items[0].substring(0, 1));
                    feed.setSlot(items[0].substring(1, 3));
                    info.getFeeders().add(feed);
                }
                List<String> chipCount = CommPub.findAllChips(chips, feed.getKey());
                if (chipCount != null && chipCount.size() > 0)
                {
                    feed.getChips().addAll(chipCount);
                }

            }
        }
    }

}

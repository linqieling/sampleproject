package moredev.productionctrl.technology.materialconfiguration.util.file.fuji;


import moredev.productionctrl.technology.materialconfiguration.util.datatable.FeedTable;
import moredev.productionctrl.technology.materialconfiguration.util.datatable.Feeder;
import moredev.productionctrl.technology.materialconfiguration.util.datatable.ResultInfo;
import moredev.productionctrl.technology.materialconfiguration.util.filereader.FujiFileReader;
import org.dom4j.Node;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

/**
 *
 * @Title FUJI
 * @description
 * @ClassName FujiSeries
 * @author liuzq
 * @version 1.0 developer 2018-1-17 created
 * @see FujiSeries
 * @since 2018-1-17
 * @Copyright: Copyright (c) 2018
 * @Company: morelean
 */
public class FujiSeries
{
    private static final Logger logger = LoggerFactory.getLogger(FujiSeries.class); 
    public static ResultInfo anylizeResult(MultipartFile file)
    {
        ResultInfo info = new ResultInfo();

        FeedTable table = anylize(file, info);
        if (table != null)
        {
            //CommPub.sortFeeder(table);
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
        FeedTable feedTable = new FeedTable();
        try
        {
            FujiFileReader reader = new FujiFileReader();
            reader.loadFile(file.getInputStream());
            for (FUJIMachine tmpMachine : reader.Machines)
            {
                for (Node tmpNode : tmpMachine.readFeederNodes(tmpMachine))
                {
                    String tmpSlots = tmpNode.selectSingleNode("fsSetPos").getText();// .InnerText;
                    String[] tmpTableInfo = tmpSlots.replace(" ", "").split("-");

                    if (tmpTableInfo.length != 2)
                    {
                        continue;
                    }
                    String tmpTable = tmpTableInfo[0];
                    String tmpSlot = tmpTableInfo[1];
                    String tmpTray = "";
                    if (tmpNode.selectSingleNode("pkgInfoPkgType").getText().equals("Tray"))
                    {
                        tmpTray = "T";
                    }
                    Feeder tmpFeeder = new Feeder();
                    tmpFeeder.setKey(tmpMachine.getMachineName() + "_" + tmpSlot);
                    tmpFeeder.setMachine(tmpMachine.getMachineName());
                    tmpFeeder.setPartCode(tmpNode.selectSingleNode("fsPartNum").getText());
                    tmpFeeder.setSlot(tmpTray + tmpSlot);
                    tmpFeeder.setTable(tmpTable);
                    tmpFeeder.setSizeDesc(tmpNode.selectSingleNode("pkgInfoTapeWidth").getText());

                    List<String> tmpChips = getSlotChips(tmpMachine, tmpSlots);
                    tmpFeeder.getChips().addAll(tmpChips);
                    feedTable.getFeeders().add(tmpFeeder);
                    feedTable.setLot(tmpMachine.getJobName(tmpMachine));
                }
            }
        }
        catch (Exception e)
        {
            logger.error("解析的文件格式不正确:",e);
            // TODO: handle exception
            resinfo.setRes("NG:" + "解析的文件格式不正确");
            return null;
        }
        resinfo.setRes("OK:" + "文件解析成功");
        return feedTable;

    }

    /**
     *
     * 点位
     *
     * @param tmpMachine
     * @param tmpSlots
     * @return
     * @throws Exception
     */
    private static List<String> getSlotChips(FUJIMachine tmpMachine, String tmpSlots) throws Exception
    {
        List<String> tmpChips = new ArrayList<String>();
        for (Node tmpNode : tmpMachine.readPartNodes(tmpMachine,tmpSlots))
        {
            String tmpChip = tmpNode.selectSingleNode("seqRef").getText();
            if (!tmpChips.contains(tmpChip))
            {
                tmpChips.add(tmpChip);
            }
        }
        return tmpChips;
    }
}


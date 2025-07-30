package moredev.productionctrl.technology.materialconfiguration.util.file.fuji;

import java.util.Dictionary;
import java.util.List;
import java.util.Map;

import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.DocumentHelper;
import org.dom4j.Node;
/**
 *
 * @Title FUJI
 * @description 〉
 * @ClassName FUJIMachine
 * @author liuzq
 * @version 1.0 developer 2018-1-17 created
 * @see FUJIMachine
 * @since 2018-1-17
 * @Copyright: Copyright (c) 2018
 * @Company: morelean
 */
public class FUJIMachine {
    public String MachineName;

    public Dictionary<String, String> Files;

    public Map<String, String> mapFiles;

    public Map<String, String> getMapFiles()
    {
        return mapFiles;
    }

    public void setMapFiles(Map<String, String> mapFiles)
    {
        this.mapFiles = mapFiles;
    }

    public String getMachineName()
    {
        return MachineName;
    }

    public void setMachineName(String machineName)
    {
        MachineName = machineName;
    }

    public Dictionary<String, String> getFiles()
    {
        return Files;
    }

    public void setFiles(Dictionary<String, String> files)
    {
        Files = files;
    }



    public List<Node> readFeederNodes(FUJIMachine fujiMachine) throws DocumentException
    {
        String xml = fujiMachine.getMapFiles().get("Feeder");
        Document xmlDoc = DocumentHelper.parseText(xml);
        List<Node> tmpNodes = xmlDoc.selectNodes("FeederReportUnit/Unit");
        return tmpNodes;
    }

    public String getJobName(FUJIMachine fujiMachine) throws DocumentException
    {
        String xml = fujiMachine.getMapFiles().get("Header");
        Document xmlDoc = DocumentHelper.parseText(xml);
        Node tmpNode = xmlDoc.selectSingleNode("TimingReportHeader/Header[position()>1][McName='"+fujiMachine.getMachineName()+"']");
        return tmpNode.selectSingleNode("JobName").getText();
    }

    public List<Node> readPartNodes(FUJIMachine fujiMachine) throws DocumentException
    {
        String xml = fujiMachine.getMapFiles().get("Part");
        Document xmlDoc = DocumentHelper.parseText(xml);
        List<Node> tmpNodes = xmlDoc.selectNodes("PartReportUnit/Unit[position()>1]");
        return tmpNodes;
    }

    public List<Node> readPartNodes(FUJIMachine fujiMachine, String tmpSlots) throws DocumentException
    {
        String xml = fujiMachine.getMapFiles().get("Part");
        Document xmlDoc = DocumentHelper.parseText(xml);
        List<Node> tmpNodes = xmlDoc.selectNodes("PartReportUnit/Unit[position()>1][fsSetPos='"+tmpSlots+"']");
        return tmpNodes;
    }

}

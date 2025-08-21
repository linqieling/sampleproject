package moredev.productionctrl.packmanage.packoperation.modelview.component;

//import com.fazecast.jSerialComm.SerialPort;
import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.common.utils.tools.DataUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import sync.SyncBase;

import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 保存重量
 * @Author suh
 */
public class SaveWeightServiceImpl implements FuncService {

    private final Log log = LogFactory.getLog(this.getClass());

    @Override
    public <T> T exeFunc(ModelRequestContext context) {
        try {
//            log.info("[产品包装-临时-保存重量]---------------》进入接口《----------------------");
            Map<String, Object> resultMsg = new HashMap<String, Object>();
            Map<String, Object> map = DataUtils.getAddData(context);
            String packWeight = DataUtils.getMapString(map, "packWeight");// 重量
            String productCodeId = DataUtils.getMapString(map, "productCode");// 产品ID
            String station = DataUtils.getMapString(map, "station");// 工位
            String IsCaseSealing = DataUtils.getMapString(map, "IsCaseSealing");// 是否封箱
            productCodeId = productCodeId.replace("[", "").replace("]", "");
//            log.info("[产品包装-临时-保存重量]---------------》packWeight："+packWeight);
//            log.info("[产品包装-临时-保存重量]---------------》productCodeId："+productCodeId);
//            log.info("[产品包装-临时-保存重量]---------------》station："+station); 

            //重量排空
            if(StringUtils.isBlank(packWeight)){
                return (T) Result.fail("重量不能为空!");
            }
            //获取在制信息
            List<Map<String,Object>> list = getInProcessInfo(productCodeId,station);
            if (list.size() == 0){
                return (T) Result.fail("异常，未获取到当前产品在制信息!");
            }
            //检查是否存在在制信息
//            if (list.size() > 0){
//                return (T) Result.fail("存在在制信息，请先完成包装再输入重量!");
//            }
            //获取电子秤重量
//            Map<String,Object> weightMap = getWeight();
//            log.info("[产品包装-临时-保存重量]---------------》电子秤信息："+weightMap);
//            if (weightMap.get("code").equals("-1")){
//                return (T) Result.fail("保存数量失败!" + weightMap.get("msg"));
//            }
            String itemSn = list.get(0).get("pack_sn").toString();
            String sql = "UPDATE t_suh_pack_print SET pack_weight = ? WHERE pack_sn = ? ";
            ServiceFacade.getDaoSupport().executeSQL( sql,packWeight,itemSn);
            //是否满足产品包装数
            sql = "SELECT COUNT(1) FROM t_suh_pack_in_process WHERE model_code = ? AND station = ? AND pack_sn = ? AND plan_num = pack_num";
            int count = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[]{productCodeId,station,itemSn});
            if (count > 0 || IsCaseSealing.equals("Y")){
                //更新主表状态
                sql = "UPDATE T_SUH_PACK_PRINT SET pack_status = '3' WHERE pack_sn = ? ";
                ServiceFacade.getDaoSupport().executeSQL( sql,itemSn);
                //更新在制状态
                sql = "UPDATE T_SUH_PACK_IN_PROCESS SET ip_status = '3',END_TIME = NOW() WHERE pack_sn = ? ";
                ServiceFacade.getDaoSupport().executeSQL( sql,itemSn);
            }
            //获取当前在制包信息
            sql = "SELECT COUNT(1) FROM t_suh_pack_print_info WHERE pack_id = (SELECT id FROM t_suh_pack_print WHERE pack_sn = ?) AND bag_status = '1' AND bag_plan_num = bag_num";
//            log.info("[产品包装-临时-保存重量]---------------》itemSn："+itemSn);
            count = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[]{itemSn});
            if (count > 0){
                //更新在制包状态
                sql = "UPDATE t_suh_pack_print_info SET bag_status = '3',bag_weight =? WHERE pack_id = (SELECT id FROM t_suh_pack_print WHERE pack_sn = ?) AND bag_status = '1' ";
                ServiceFacade.getDaoSupport().executeSQL( sql,packWeight,itemSn);
            }
            //是否满足袋包数量
            sql = "";
            resultMsg.put("code","1");
            resultMsg.put("msg","保存数量成功！");
            resultMsg.put("itemSn",itemSn);
            return (T) Result.success("保存数量成功！", resultMsg);
        }catch (Exception e){
            log.error("[产品包装-临时-保存重量]---------------》报错"+ SyncBase.printError(e));
            return (T) Result.fail("保存数量失败!" + e.getMessage());
        }
    }


    /**
     * 获取在制信息
     * @return
     */
    public List<Map<String,Object>> getInProcessInfo(String productCodeId,String station){
        String sql = "SELECT * FROM t_suh_pack_in_process WHERE ip_status = '1' AND model_code = ? AND station = ? ";
        List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{productCodeId,station});
        if (list.size() == 0){
            sql = "SELECT * FROM t_suh_pack_in_process WHERE ip_status = '3' AND model_code = ? AND station = ? ORDER BY end_time desc LIMIT 1 ";
            list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{productCodeId,station});
        }
        return list;
    }

    /**
     * 获取电子秤重量
     * @return
     */
//    public Map<String,Object> getWeight() throws Exception {
//        Map<String,Object> resMap = new HashMap<>();
//        SerialPort comPort = SerialPort.getCommPort("COM9"); // 替换为你的串口名称
//        comPort.setComPortParameters(9600, 8, 1, 0); // 设置串口参数
//        comPort.setComPortTimeouts(SerialPort.TIMEOUT_READ_BLOCKING, 5000, 0); // 使用阻塞模式，设置超时
//        try {
//            if (comPort.openPort()) {
//                try {
//                    byte[] buffer = new byte[64]; // 增加缓冲区大小
//                    int bytesRead = comPort.readBytes(buffer, buffer.length);
//                    if (bytesRead > 0) {
//                        String data = new String(buffer, 0, bytesRead, StandardCharsets.UTF_8); // 确保使用正确的字符集
//                        // 解析data，提取重量信息
//                        String num = data.substring(data.indexOf("g") - 6,data.indexOf("g")+1);
//                        num = num.replaceAll(" ","");
//                        resMap.put("code","1");
//                        resMap.put("weight",num);
//                        resMap.put("msg","获取重量成功！");
//                        return resMap;
//                    }
//                } finally {
//                    comPort.closePort(); // 确保关闭串口
//                }
//            } else {
//                resMap.put("code","-1");
//                resMap.put("weight","");
//                resMap.put("msg","电子秤未连接！");
//                System.out.println("Unable to open serial port!");
//                return resMap;
//            }
//        } catch (Exception e) {
//            throw new Exception(e.getMessage());
//        }
//        return resMap;
//    }

}

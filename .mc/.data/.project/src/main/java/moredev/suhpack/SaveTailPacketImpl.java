package moredev.suhpack;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.common.utils.tools.DataUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import sync.SyncBase;

import java.util.HashMap;
import java.util.Map;

/**
 * 保存尾包打印信息
 */
public class SaveTailPacketImpl implements FuncService
{
    private final Log log = LogFactory.getLog(this.getClass());

    @Override
    public <T> T exeFunc(ModelRequestContext context) {
        Map<String, Object> resultMsg = new HashMap<String, Object>();
        log.info("[产品包装-临时-保存存尾包打印信息]---------------》进入接口《----------------------");
        try {
            Map<String, Object> map = DataUtils.getAddData(context);
            String packSn = DataUtils.getMapString(map, "packSn");// 包装SN
            String  sql = "SELECT COUNT(1) FROM t_suh_pack_print WHERE pack_sn = ? AND pack_status = '3' ";
            int count = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[]{packSn});
            log.info("[产品包装-临时-保存存尾包打印信息]---------------》packSn："+packSn);
            log.info("[产品包装-临时-保存存尾包打印信息]---------------》count："+count);
            if (count > 0){
                sql = "UPDATE t_suh_pack_print SET is_tail_packet_print = 'Y' WHERE pack_sn = ? ";
                ServiceFacade.getDaoSupport().executeSQL( sql,packSn);
                resultMsg.put("code","1");
                resultMsg.put("msg","保存尾包打印信息成功");
            }
            //更新袋包打印状态
            sql = "UPDATE t_suh_pack_print_info SET is_print = 'Y' WHERE pack_id = (SELECT ID FROM t_suh_pack_print WHERE PACK_SN = ?) and is_print = 'N' ";
            ServiceFacade.getDaoSupport().executeSQL( sql,packSn);
            return (T) Result.success("保存尾包打印信息成功！", resultMsg);
        }catch (Exception e){
            resultMsg.put("code","-1");
            resultMsg.put("msg","保存尾包打印信息失败");
            log.error("[产品包装-临时-保存存尾包打印信息]---------------》报错"+ SyncBase.printError(e));
            return (T) Result.fail("保存尾包打印信息失败!" + e.getMessage());
        }
    }
}

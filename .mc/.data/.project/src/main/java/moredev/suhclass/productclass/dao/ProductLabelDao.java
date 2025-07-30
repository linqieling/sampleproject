package moredev.suhclass.productclass.dao;

import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.common.barcode.GetSnService;
import moredev.productionctrl.packagemanage.productworkreport.model.entity.WipTrackingLot;
import moredev.suhclass.productclass.model.entity.ScElectricalMeasurementPrint;
import moredev.wmsinfo.receivemanagement.model.entity.WmsReceiveItem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.json.JSONObject;
import org.springframework.stereotype.Service;
import sync.SyncBase;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ProductLabelDao {

    private static final Logger LOGGER = LoggerFactory.getLogger(ProductLabelDao.class);
    private static DaoSupport daoSupport = ServiceFacade.getDaoSupport();

    /**
     * 打印标签保存重量 
     * @param
     * @return
     */
    public Map<String, Object> saveWeight(UserPrincipal userPrincipal, Map<String, Object> map) throws Exception{
        LOGGER.info("[打印标签保存重量 ] -----------333333333333333333333333333-------------");
        String pro_sn = String.valueOf(map.get("pro_sn")); 
        String id = String.valueOf(map.get("id"));
        String weight = String.valueOf(map.get("weight"));

        WipTrackingLot wipTrackingLot = new WipTrackingLot();
        wipTrackingLot.setActualWeight(weight);
        wipTrackingLot.setProSn(pro_sn);
        wipTrackingLot.setId(id);
        daoSupport.update(wipTrackingLot);

        Map<String, Object> resMap = new HashMap<String, Object>();//response
        resMap.put("code","200");
        resMap.put("msg", "保存成功");
        return resMap; 
    }

}

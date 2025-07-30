package moredev.suhpack;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.more.fw.api.http.IHttpService;
import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.result.Result;
import com.more.fw.sdk.ServiceFacade;
import moredev.suhclass.gatherinfo.model.entity.PmStationInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import sync.SyncBase;

import java.util.*;


/**
 *
 * @author 苏航
 * 2024-11-28
 */
public class SaveStationInfoImpl implements IHttpService<Object>  {

    @Override
    public Object exeFunc(IHttpServiceContext context) {
        Logger LOGGER = LoggerFactory.getLogger(this.getClass());
        Map<String, Object> resultMap = new HashMap<String, Object>();
        String dataList = context.parseRequestBodyAsJson();
        LOGGER.info("[保存采集信息接口] 进入接口，参数信息 ---------------》"+dataList);
        try{
            JSONObject jsonObject = (JSONObject) JSONObject.parse(dataList);
            if (jsonObject.containsKey("SnCode")){
                LOGGER.info("[保存采集信息接口] 开始保存 ------------------》");
                List<PmStationInfo> list = new ArrayList<PmStationInfo>();
                String snCode = jsonObject.getString("SnCode");
                LOGGER.info("[保存采集信息接口] SnCode ------------------》"+snCode);
                JSONArray jsonArray = JSONArray.parseArray(jsonObject.getString("Content"));
                PmStationInfo pmStationInfo;
                for (Object obj : jsonArray) {
                    pmStationInfo = new PmStationInfo();
                    JSONObject content = (JSONObject) JSONObject.parse(obj.toString());
                    String sValue = content.getString("Value");
                    String sName = content.getString("Name");
                    pmStationInfo.setId(SyncBase.GetUUid());
                    pmStationInfo.setDeptId("5f374e50f4b14de2b43227335901bbf2");
                    pmStationInfo.setCreateUser("92cb9e0ea164219de0530c05a0bec331");
                    pmStationInfo.setCreateTime(new Date());
                    pmStationInfo.setDataAuth("FA174AFF136D496A87B65443D22357E3");
                    pmStationInfo.setDataVersion(new Long("0"));
                    pmStationInfo.setSnCode(snCode);
                    pmStationInfo.setSName(sName);
                    pmStationInfo.setSValue(sValue);
                    list.add(pmStationInfo);
                }
                ServiceFacade.getDaoSupport().insertBatch(list);
                resultMap.put("code","1");
                resultMap.put("msg","保存成功");
                LOGGER.info("[保存采集信息接口] 保存成功 ------------------》");
            }else{
                resultMap.put("code","-1");
                resultMap.put("msg","没有要保存的信息！");
            }
        }catch (Exception e){
            resultMap.put("code","-1");
            resultMap.put("msg","保存出现异常，请联系MES人员！");
            LOGGER.error("[保存采集信息接口] 保存出现异常 ------------------》" + SyncBase.printError(e));
        }
        return Result.success(resultMap);
    }
}

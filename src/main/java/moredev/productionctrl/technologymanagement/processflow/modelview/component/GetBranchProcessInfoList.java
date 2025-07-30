
package moredev.productionctrl.technologymanagement.processflow.modelview.component;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.MapKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import moredev.productionctrl.technologymanagement.processflow.model.entity.CoTechnicsModel;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
   *   获取分支半成品列表	
 * @author 张庭枫
 * 2023-07-12
 */
public class GetBranchProcessInfoList implements FuncService {
	
    /**
     * 操作功能类源码
     *
     * @return T
     * @context 业务模型相关请求上下文
     */
    @Override
    public <T> T exeFunc(ModelRequestContext context) {
        //获取工艺ID
        String requestPostData = context.getRequestPostData();
        JSONObject jsonObject = new JSONObject(requestPostData);
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        String techId = "";
        if (jsonObject.has("techId")) {
            techId = (String) jsonObject.get("techId");
        } else {
            return (T) Result.fail("工艺信息有误!");
        }
        Map<String, Object> newMap = new HashMap<>();
        //查询获取分支开始工序初始化信息列表
        String sql1 = "SELECT GROUP_ID, GROUP_CODE, GROUP_NAME FROM T_CO_TECHNICS_ROUTE_GROUP WHERE START_FLAG = 'Y' AND BRANCH_PROCESS = 'Y' AND TECH_ID = ?";
        List<Map<String, Object>> mapList1 = daoSupport.queryForMapList(sql1, new Object[]{techId});
        List<Map<String, Object>> maps1 = new ArrayList<Map<String, Object>>() {
        };
        if (mapList1.size() > 0) {
            maps1 = mapList1.stream().map(item -> {
                Map<String, Object> caseMap = MapKit.toCamelCaseMap(item);
                return caseMap;
            }).collect(Collectors.toList());
        }
        //查询获取工序信息列表
        StringBuilder sql2 = new StringBuilder()
                .append("SELECT\n")
                .append("\tT1.ID AS \"ID\",\n")
                .append("\tT1.GROUP_ID,\n")
                .append("\tT1.GROUP_CODE,\n")
                .append("\tT1.GROUP_NAME,\n")
                .append("\tT1.ITEM_CODE_ID,\n")
                .append("\tT1.BARCODE_ID,\n")
                .append("\tT1.DEMAND_COUNT,\n")
                .append("\tT2.RULE_NAME,\n")
                .append("\tT3.ITEM_NAME,\n")
                .append("\tT1.BATCH_QUANTITY,\n")
                .append("\tT3.ITEM_CODE\n")
                .append("FROM\n")
                .append("\tT_CO_TECHNICS_BRANCH_PROCESS T1\n")
                .append("\tLEFT JOIN T_CO_BARCODE_RULE T2 ON T2.ID = T1.BARCODE_ID\n")
                .append("\tLEFT JOIN T_CO_ITEM T3 ON T3.ID = T1.ITEM_CODE_ID\n")
                .append("WHERE\n")
                .append("\tT1.TECH_ID = ?\n");
        List<Map<String, Object>> mapList2 = daoSupport.queryForMapList(sql2.toString(), new Object[]{techId});
        List<Map<String, Object>> maps2 = new ArrayList<Map<String, Object>>() {};
        if (mapList2.size() > 0) {
            maps2 = mapList2.stream().map(MapKit::toCamelCaseMap).collect(Collectors.toList());
        }
        //查询是否关联产品
        IWrapper<CoTechnicsModel> coTechnicsModelWrapper = WrapperBuilder.create(CoTechnicsModel.class);
        coTechnicsModelWrapper.eq(CoTechnicsModel::getTechId, techId);
        long count = daoSupport.count(coTechnicsModelWrapper);
        newMap.put("isConnectProduct", count > 0 ? Boolean.TRUE : Boolean.FALSE);
        newMap.put("initList", maps1);
        newMap.put("newList", maps2);
        return (T) Result.success(newMap);
    }
}

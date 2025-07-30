
package moredev.test01.testmpl.port.http;

import com.more.fw.api.http.IHttpService;
import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.orm.TransactionSupport;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.common.tools.CollKit;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.MapKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * IHttpService<T> 根据面板配置的返回值类型（JSON,对象,Xml）自行定义此泛型
 *
 * @author 张华 2023-02-28
 */
public class RepairActionBarTargetKeys implements IHttpService<String> {
    private static final Logger logger = LoggerFactory.getLogger(RepairActionBarTargetKeys.class);

    @Override
    public String exeFunc(IHttpServiceContext context) {
        String parameterPageId = context.getRequest().getParameter("pageId");
        String update = context.getRequest().getParameter("update");
        StringBuilder sb = new StringBuilder();
        final String sqlTargetKeys = "SELECT ID,PARENT_KEY,OPTIONS,PAGE_ID FROM MS_UI_SCHEMAS WHERE X_COMPONENT='ActionBar' AND OPTIONS LIKE '%targetKeys%'";
        final DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        List<Map<String, Object>> targetKeysList = daoSupport.queryForMapList(sqlTargetKeys);
        sb.append("含targetKeys的列表个数:").append(targetKeysList.size()).append("\n");
        Map<String, String> updateSqlMap = MapKit.newHashMap();
        for (Map<String, Object> item : targetKeysList) {
            String parentKey = MapKit.getStr(item, "PARENT_KEY");
            String id = MapKit.getStr(item, "ID");
            String pageId = MapKit.getStr(item, "PAGE_ID");
            if (StrKit.isNotBlank(parameterPageId) && !StrKit.equals(parameterPageId, pageId)) {
                continue;
            }
            Map<String, Object> optionsMap = JsonKit.jsonToMap(MapKit.getStr(item, "OPTIONS"), String.class, Object.class);
            if (MapKit.isEmpty(optionsMap)) {
                continue;
            }
            Object targetKeysObj = MapKit.get(MapKit.get(optionsMap, "x-component-props", Map.class), "targetKeys", List.class);
            //logger.info("targetKeys的类型：{}", targetKeysObj.getClass());
            List targetKeys = (List) targetKeysObj;
            if (CollKit.isEmpty(targetKeys)) {
                logger.info("targetKeys列表为空:{}", id);
                continue;
            }
            if (targetKeys.size() > 1) {
                sb.append("targetKeys有多个:").append(id).append("\n");
                continue;
            }
            final String sqlMcSubform = "SELECT NAME FROM MS_UI_SCHEMAS WHERE PARENT_KEY=? AND (X_COMPONENT = 'McSubform')";
            List<Map<String, Object>> sqlMcSubformList = daoSupport.queryForMapList(sqlMcSubform, parentKey);
            if (sqlMcSubformList.size() < 1) {
                logger.info("mcSubform列表为空:{}#{}", id, parentKey);
                continue;
            }
            if (sqlMcSubformList.size() > 1) {
                sb.append("有多个McSubform兄弟:").append(parentKey).append("\n");
                continue;
            }
            String newTargetName = MapKit.getStr(sqlMcSubformList.get(0), "NAME");
            for (Object targetKey : targetKeys) {
                String targetKeyStr = StrKit.toString(targetKey);
                if (StrKit.isNotBlank(targetKeyStr) && !StrKit.equals(targetKeyStr, newTargetName)) {
                    //sb.append("需要更新targetKeys:").append(id).append("#").append(targetKeyStr).append("→")
                    //        .append(newTargetName).append("#").append(pageId).append("\n");
                    String options = StrKit.replace(MapKit.getStr(item, "OPTIONS"), "\"" + targetKeyStr + "\"", "\"" + newTargetName + "\"");
                    String updateSql = "update MS_UI_SCHEMAS set OPTIONS='" + options + "' where id='" + id + "'";
                    updateSqlMap.put(id, updateSql);
                    sb.append(updateSql).append("\n");
                }
            }
        }
        if (!updateSqlMap.isEmpty() && Boolean.parseBoolean(update)) {
            //执行入库
            //创建备份表
            String bakTableName = "SCHEMAS_BAK_JOIN2_" + (System.currentTimeMillis() / 1000);
            String bakIds = "('" + updateSqlMap.keySet().stream().collect(Collectors.joining("','")) + "')";
            final String createTableSql = "create table " + bakTableName + " AS SELECT * FROM MS_UI_SCHEMAS where id in " + bakIds;
            daoSupport.executeDDL(createTableSql);
            TransactionSupport transaction = ServiceFacade.getTransactionSupport();
            JdbcTransactionStatus status = null;
            try {
                status = transaction.getTransactionManager().getTransaction();
                for (String sql : updateSqlMap.values()) {
                    daoSupport.executeSQL(sql);
                }
                transaction.getTransactionManager().commit(status);
            } catch (Exception e) {
                transaction.getTransactionManager().rollback(status);
                daoSupport.executeDDL("drop table " + bakTableName);
                throw e;
            }
        }
        return sb.toString();
    }

}

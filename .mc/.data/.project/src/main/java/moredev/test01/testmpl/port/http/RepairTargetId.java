
package moredev.test01.testmpl.port.http;

import com.more.fw.api.http.IHttpService;
import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.orm.TransactionSupport;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.pager.Pager;
import com.more.fw.api.pager.PagingResult;
import com.more.fw.common.tools.CollKit;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.MapKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.stream.Collectors;

/**
 * IHttpService<T> 根据面板配置的返回值类型（JSON,对象,Xml）自行定义此泛型
 *
 * @author 张华
 * 2023-04-11
 */
public class RepairTargetId implements IHttpService<String> {
    private static final Logger logger = LoggerFactory.getLogger(RepairTargetId.class);

    @Override
    public String exeFunc(IHttpServiceContext context) {
        String parameterPageId = context.getRequest().getParameter("pageId");
        String update = context.getRequest().getParameter("update");
        final Map<String, String> updateSqlMap = MapKit.newHashMap();
        final String sqlTargetIdNull = "SELECT ID,X_BUSINESS_PROPS,TARGET_PAGE_ID,PAGE_ID FROM MS_UI_SCHEMAS WHERE ID > ? ORDER BY ID ASC";
        final DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        String lastId = "0";
        Pager pager = Pager.byLimit(0, 500);
        int total = 0;
        while (true) {
            logger.info("修复targetId扫描ID#{}", lastId);
            PagingResult<Map<String, Object>> result = daoSupport.pageForMapList(sqlTargetIdNull, pager, lastId);
            if (CollKit.isEmpty(result.getItems())) {
                break;
            }
            for (Map<String, Object> item : result.getItems()) {
                String id = MapKit.getStr(item, "id");
                String targetPageId = MapKit.getStr(item, "TARGET_PAGE_ID");
                if (StrKit.isNotBlank(targetPageId)) {
                    continue;
                }
                String pageId = MapKit.getStr(item, "PAGE_ID");
                if (StrKit.isNotBlank(parameterPageId) && !StrKit.equals(parameterPageId, pageId)) {
                    continue;
                }
                String businessPropsStr = MapKit.getStr(item, "X_BUSINESS_PROPS");
                if (StrKit.isBlank(businessPropsStr)) {
                    continue;
                }
                Map<String, Object> businessPropsObj = JsonKit.jsonToMap(businessPropsStr, String.class, Object.class);
                targetPageId = MapKit.getStr(businessPropsObj, "target");
                if (StrKit.isBlank(targetPageId)) {
                    continue;
                }
                String targetSourceType = MapKit.getStr(businessPropsObj, "targetSourceType");
                if (!StrKit.equals(targetSourceType, "wisform")) {
                    continue;
                }
                String targetType = MapKit.getStr(businessPropsObj, "targetType");
                if (StrKit.equals(targetType, "url")) {
                    continue;
                }
                if (!StrKit.equals(targetType, "page") && !StrKit.equals(targetType, "new")) {
                    logger.info("修复targetId扫描发现异常#{}#{}", id, targetType);
                }
                //校验一下targetPageId是否是页面
                String sqlPage = "select id from MS_PAGE where id=?";
                Map<String, Object> msPage = daoSupport.queryForMap(sqlPage, targetPageId);
                if (msPage == null || msPage.isEmpty()) {
                    logger.info("修复targetId扫描发现异常，非页面#{}#{}#{}", id, targetType, targetPageId);
                    continue;
                }
                String updateSql = "update MS_UI_SCHEMAS set TARGET_PAGE_ID='" + targetPageId + "' where ID='" + id + "'";
                updateSqlMap.put(id, updateSql);
            }
            total += result.getItems().size();
            lastId = MapKit.getStr(result.getItems().get(result.getItems().size() - 1), "id");
        }
        logger.info("结束修复targetId扫描#{}/{}", updateSqlMap.size(), total);

        if (!updateSqlMap.isEmpty() && Boolean.parseBoolean(update)) {
            //执行入库
            //创建备份表
            String bakTableName = "SCHEMAS_BAK_TARGET_ID_0411";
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
        return StrKit.join("\n", updateSqlMap.values());
    }

}

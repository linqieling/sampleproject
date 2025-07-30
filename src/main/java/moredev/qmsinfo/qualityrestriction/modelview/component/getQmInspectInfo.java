
package moredev.qmsinfo.qualityrestriction.modelview.component;

import java.util.Map;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.sdk.ServiceFacade;

import cn.hutool.core.lang.Assert;
/**
 *
 * @author 张庭枫
 * 2024-02-27
 */
public class getQmInspectInfo implements FuncService
{
   /**
       * 操作功能类源码
       * @context 业务模型相关请求上下文
       * @return Object
   */
    @Override
	public Result<Map<String,Object>> exeFunc(ModelRequestContext context) {
    	String requestPostData = context.getRequestPostData();
    	Map<String, String> map = JsonKit.jsonToMap(requestPostData, String.class, String.class);
    	String dataAuth = Assert.notBlank(map.get("dataAuth"));
        String docId = Assert.notBlank(map.get("docId"));
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        String sql = "SELECT\n" +
                "\tTQII.ID AS \"id\",\n" +
                "\tTQII.DEPT_ID AS \"deptId\",\n" +
                "\tSU_EDIT_USER.NAME AS \"createUser\",\n" +
                "\tTO_CHAR(TQII.CREATE_TIME, 'yyyy-MM-dd HH:mm:ss') AS \"createTime\",\n" +
                "\tSU_EDIT_USER.NAME AS \"editUser\",\n" +
                "\tTO_CHAR(TQII.EDIT_TIME, 'yyyy-MM-dd HH:mm:ss') AS \"editTime\",\n" +
                "\tTQII.DATA_AUTH AS \"dataAuth\",\n" +
                "\tTQII.REAL_QTY AS \"realQty\",\n" +
                "\tTQII.ERROR_QTY AS \"errorQty\",\n" +
                "\tTQII.PRESSURE AS \"pressure\",\n" +
                "\tTQII.TEMPERATURE AS \"temperature\",\n" +
                "\tTQII.HUMIDITY AS \"humidity\",\n" +
                "\tTQII.TEST_RESULT AS \"testResult\",\n" +
                "\tTQII.TEST_START_TIME AS \"testStartTime\",\n" +
                "\tTQII.TEST_END_TIME AS \"testEndTime\",\n" +
                "\tSU_SEND_USER.NAME AS \"sendUser\",\n" +
                "\tTO_CHAR(TQII.SEND_END_TIME, 'yyyy-MM-dd HH:mm:ss') AS \"sendEndTime\",\n" +
                "\tTQSC.CONFIG_NAME AS \"configId\",\n" +
                "\tTQII.ITEM_CODE_ID AS \"itemCodeId\",\n" +
                "\tTQII.CUST_ID AS \"custId\",\n" +
                "\tTQII.REVIEW_RESULT AS \"reviewResult\",\n" +
                "\tTQII.DOC_SOURCE AS \"docSource\",\n" +
                "\tTQII.CONNECT_DOC AS \"connectDoc\",\n" +
                "\tTQII.AUDIT_USER AS \"auditUser\",\n" +
                "\tTQII.AUDIT_TIME AS \"auditTime\",\n" +
                "\tTQII.CANCEL_USER AS \"cancelUser\",\n" +
                "\tTQII.CANCEL_TIME AS \"cancelTime\",\n" +
                "\tTQII.FILE_NAME AS \"fileName\",\n" +
                "\tTQII.FILE_PATH AS \"filePath\",\n" +
                "\tTQII.FILE_DISPLAY_NAME AS \"fileDisplayName\",\n" +
                "\tTQII.MEMO AS \"memo\",\n" +
                "\tTQII.DOC_TYPE AS \"docType\",\n" +
                "\tTQII.AREA_SN AS \"areaSn\",\n" +
                "\tTQII.TEST_USER AS \"testUser\",\n" +
                "\tTQII.TYPE_SETTING_ID AS \"typeSettingId\",\n" +
                "\tTQII.IS_REVIEW AS \"isReview\",\n" +
                "\tTQII.DOC_NO AS \"docNo\",\n" +
                "\tTQII.TEST_STEP AS \"testStep\",\n" +
                "\tTQII.SAMPLE_TYPE AS \"sampleType\",\n" +
                "\tTQII.IS_URGENT AS \"isUrgent\",\n" +
                "\tTQII.PLAN_ID AS \"planId\",\n" +
                "\tSD.NAME AS \"sendDept\",\n" +
                "\tTQII.STATUS AS \"status\",\n" +
                "\tTQII.SEND_QTY AS \"sendQty\",\n" +
                "\tTQII.PLAN_QTY AS \"planQty\",\n" +
                "\tTQII.SUPPLIER_ID AS \"supplierId\",\n" +
                "\tTQII.GROUP_CODE AS \"groupCode\",\n" +
                "\tTQII.SCHEME_ID AS \"schemeId\",\n" +
                "\tTQII.DATA_VERSION AS \"dataVersion\"\n" +
                "FROM\n" +
                "\tT_QM_INSPECT_INFO TQII \n" +
                "LEFT JOIN SY_USER SU_CREATE_USER ON \n" +
                "\tSU_CREATE_USER.ID = TQII.CREATE_USER \n" +
                "LEFT JOIN SY_USER SU_EDIT_USER ON \n" +
                "\tSU_EDIT_USER.ID = TQII.EDIT_USER \n" +
                "LEFT JOIN SY_USER SU_SEND_USER ON \n" +
                "\tSU_SEND_USER.ID = TQII.SEND_USER " +
                "LEFT JOIN T_QM_SAMPLE_CONFIG TQSC ON \r\n" + 
        		"	TQSC.ID = TQII.CONFIG_ID \r\n" + 
        		"LEFT JOIN SY_DEPT SD ON \r\n" + 
        		"	SD.ID = TQII.SEND_DEPT " +
                "WHERE\n" +
                "\tTQII.ID = ? AND TQII.DATA_AUTH = ?";
        Map<String, Object> sqlMap = daoSupport.queryForMap(sql, new Object[]{docId, dataAuth});
        return Result.success(sqlMap);
	}
}

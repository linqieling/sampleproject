
package moredev.supplychain.wmspo.sched.task.jobx;

import java.util.ArrayList;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;

import com.more.buss.db.parameterconfig.SysParameterIni;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.timer.ExecutionWorkContext;
import com.more.fw.api.timer.Job;
import com.more.fw.api.timer.JobExecutionException;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.common.cls.scm.ScmSyncUtil;
import moredev.supplychain.scmlog.model.vo.RecDocDetailInfoVo;
import moredev.supplychain.scmlog.model.vo.RecDocInfoVo;
import moredev.supplychain.supply.sched.task.jobx.util.SyncReceiveDocUtil;

/**
 * 
 * @Description:采购入库单同步供应链（N2同步到云标签）
 * @author hqj
 * @date 2022年11月21日 上午10:28:32
 */
public class PullRecDocInfo implements Job {
  /**
   * ExecutionWorkContext 任务执行上下文
   *  Map<String,Object> params 传人参数
   *  Object result 返回内容
  */
  @Override
  public void execute(ExecutionWorkContext context) throws JobExecutionException {
		try {
			String methodName = "purchaseInSyncIn";
			String modelName = "purchaseInSyncIn";
			DaoSupport daoSupport = ServiceFacade.getDaoSupport();
			SyncReceiveDocUtil syncReceiveDocUtil = new SyncReceiveDocUtil();
			List<SysParameterIni> sysParameterList = syncReceiveDocUtil.getSysParameterListWithScm();
			if (sysParameterList != null & !sysParameterList.isEmpty()) {
				for (int index = 0; index < sysParameterList.size(); index++) {

					String dataAuth = sysParameterList.get(index).getDataAuth();
					// N2同步云标签
					String sql = "SELECT COUNT(0) FROM T_SYS_PARAMETER_INI T WHERE T.VR_CLASS='WMS040' AND T.VR_VALUE='2' AND T.DATA_AUTH=? ";
					int count = daoSupport.queryForInt(sql, new Object[] { dataAuth });
					if (count > 0) {
						JSONObject params = new JSONObject();
						List<Object> dataList = new ArrayList<Object>();
						// 获取需要同步的出库信息
						sql = " SELECT T.DOC_NO AS INCODE, "
								+ "       TO_CHAR(T.CREATE_TIME, 'YYYY-MM-DD') AS CREATE_TIME, "
								+ "       T1.SUPPLIER_CODE , "
								+ "       T.DOC_STATUS AS SALES_STATUS  FROM T_WMS_RECEIVE_DOC T"
								+ " left join T_CO_SUPPLIER t1 on t1.id = t.supplier_id \r\n"
								+ " WHERE COALESCE(T.IS_SYNC_ML, 'N') = 'N'  AND T.DATA_AUTH = ?"
								+ "   AND T.DOC_STATUS = '1'  AND T.DOC_TYPE = 'DJ02' ";
						List<RecDocInfoVo> docList = daoSupport.queryForBeanList(sql,
								new Object[] { dataAuth }, RecDocInfoVo.class);
						if (docList != null && !docList.isEmpty()) {
							sql = " SELECT T.ITEM_SEQ ,T2.ITEM_CODE  ," + "T2.ITEM_NAME ,T.PLAN_QTY  "
									+ " FROM T_WMS_RECEIVE_ITEM T LEFT JOIN T_CO_ITEM T2  ON T.ITEM_CODE_ID = T2.ID "
									+ " AND T.DATA_AUTH = T2.DATA_AUTH  WHERE T.DOC_NO = ?  AND T.DATA_AUTH = ? ";
							for (int i = 0; i < docList.size(); i++) {
								List<RecDocDetailInfoVo> itemList = daoSupport.queryForBeanList(sql,
										new Object[] { docList.get(i).getInCode(), dataAuth },
										RecDocDetailInfoVo.class);
								if (itemList.size() == 0) {
									continue;
								}
								JSONObject docJo = new JSONObject(JsonKit.toJson(docList.get(i)));
								docJo.put("templateId", "");
								docJo.put("purchaseCode", "");
								docJo.put("inDetail", new JSONArray(JsonKit.toJson(itemList)));
								dataList.add(docJo);
							}
							params.put("list", dataList);
							params.put("enterpriseCode", ScmSyncUtil.getScmEnterpriseCode(dataAuth));
							params.put("SOURCE_SYSTEM", "MES");
							JSONObject result = syncReceiveDocUtil.getHttpResponse(params, modelName, methodName,
									dataAuth);
							boolean flag = result.optBoolean("success", false);
							if (flag) {
								JSONObject objectResult = result.getJSONObject("res");
								String updateSql = "";
								// 全部新增成功
								if (objectResult.get("code").equals(200)) {
									updateSql = "UPDATE T_WMS_RECEIVE_DOC set IS_SYNC_ML ='Y' WHERE DOC_NO=?  AND  DATA_AUTH = ?";
									List<Object[]> paramList = new ArrayList<Object[]>();
									for (int i = 0; i < docList.size(); i++) {
										RecDocInfoVo recDocInfoVo = docList.get(i);
										paramList.add(new Object[] { recDocInfoVo.getInCode(), dataAuth });
									}
									// 批量更新
									daoSupport.executeBatch(updateSql, paramList);
								}
							}
						}
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
  }
}

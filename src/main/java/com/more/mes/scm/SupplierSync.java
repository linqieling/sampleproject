
package com.more.mes.scm;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.api.timer.ExecutionWorkContext;
import com.more.fw.api.timer.Job;
import com.more.fw.api.timer.JobExecutionException;
import com.more.fw.common.tools.ArrayKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.common.CommonMethod;
import com.more.mes.util.desutils.sign.secure.HttpUtil;
import com.more.mes.util.desutils.sign.secure.encrypt.DESUtil;
import com.more.mes.util.desutils.sign.secure.util.EncryAndDesUtil;

import moredev.common.cls.scm.ScmSyncUtil;

/**
 * @Title 定时同步供应商信息
 * @ClassName: SupplierSync
 * @Description: 定时同步供应商信息
 * @author wangxiang
 * @date 2022-11-01 10:06:24
 */
public class SupplierSync implements Job {
	private Logger logging = LoggerFactory.getLogger(SupplierSync.class);
	/**
	 * ExecutionWorkContext 任务执行上下文 Map<String,Object> params 传人参数 Object result
	 * 返回内容
	 */
	@Override
	public void execute(ExecutionWorkContext context) throws JobExecutionException {
		// 任务开始时间
		ScmLog log = new ScmLog();
		Date startTime = new Date();
		log.setCreateTime(startTime);
		log.setClassName(this.getClass().getName());
		// TODO
		String sql = " SELECT T.DATA_AUTH FROM T_SYS_PARAMETER_INI T WHERE T.VR_CLASS='G011' AND T.VR_VALUE='1' ";
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql);
		if (list != null & !list.isEmpty()) {

			for (int index = 0; index < list.size(); index++) {
				try {
					String n2DataAuth = list.get(index).get("DATA_AUTH").toString();// MCConstants.N2_DATA_AUTH;
					Map<String, String> paramMap = new HashMap<String, String>();
					paramMap.put("model", "supplierInfoSyncs");// 接口模块名称
					paramMap.put("method", "supplierInfoSyncs");// 接口方法名称
					// 获取SCM的url
					String url = CommonMethod.getScmURL("supplierInfoSyncs", "supplierInfoSyncs", n2DataAuth);
//					Map resultMap = new HashMap();
					List<Object> dataList = new ArrayList<Object>();
					// 获取需要同步的供应商信息
					sql = " SELECT SUPPLIER_CODE,\r\n" + "       SUPPLIER_NAME,\r\n"
							+ "       coalesce(SUPPLIER_ADDRESS, '中国') SUPPLIER_ADDRESS,\r\n"
							+ "       coalesce(SUPPLIER_PHONE, '') SUPPLIER_PHONE,\r\n"
							+ "       coalesce(SUPPLIER_CONPEOPLE, '') SUPPLIER_CONPEOPLE,\r\n"
							+ "       coalesce(SUPPLIER_ADDRESS, '中国') SUPPLIER_ADDRESS,\r\n"
							+ "       SUPPLIER_SHORTNAME\r\n" + "  FROM T_CO_SUPPLIER\r\n"
							+ "  WHERE DATA_AUTH = ? and COALESCE(IS_SYNC_ML, 'N') = 'N'  \r\n";
//							"  WHERE DATA_AUTH = ?  and id = '2' \r\n" ;
					List<Map<String, Object>> supplierList = ServiceFacade.getDaoSupport().queryForMapList(sql,
							new Object[] { n2DataAuth });
					if (!supplierList.isEmpty()) {
						for (int i = 0; i < supplierList.size(); i++) {
							Map params = new HashMap();
							params.put("enterpriseCode", ScmSyncUtil.getScmEnterpriseCode(n2DataAuth));
							params.put("supplierCode", supplierList.get(i).get("SUPPLIER_CODE"));
							params.put("supplierName", supplierList.get(i).get("SUPPLIER_NAME"));
							params.put("shortName", supplierList.get(i).get("SUPPLIER_SHORTNAME"));
							params.put("contact", supplierList.get(i).get("SUPPLIER_CONPEOPLE"));
							params.put("tel", supplierList.get(i).get("SUPPLIER_PHONE"));
							params.put("domicile", "1");// 1:国内企业;2:港澳台企业;3:国外企业
							params.put("city", "福州");// 所在市
							params.put("address", supplierList.get(i).get("SUPPLIER_ADDRESS"));
							dataList.add(params);
						}
					} else {
						continue;
					}
					Map map = new HashMap();
					map.put("body", dataList);

					// 加密 参数
					EncryAndDesUtil eDes = new EncryAndDesUtil();
					Map<String, String> datas = new HashMap<String, String>();
					String body = null;
					String encryString = "";
					try {
						String bodyString = JsonKit.toJson(map);
						encryString = DESUtil.encrptString(bodyString, ScmSyncUtil.getScmAppKey(n2DataAuth));
						datas = eDes.encry(map);
						// 获取 加密后字符串
						body = datas.get("body");
					} catch (Exception e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
					HttpUtil util = new HttpUtil();
					Map resultMap = new HashMap();
					resultMap.put("body", encryString);
					JSONObject obj = new JSONObject(resultMap);
					JSONObject result1 = util.sendDataToScm(url, obj);
					boolean flag = (boolean) result1.get("success");
					if (flag) {
						JSONObject objectResult = result1.getJSONObject("res");
						String updateSql = "";
						// 全部新增成功
						if (objectResult.get("code").equals("200")) {
							updateSql = "UPDATE T_CO_SUPPLIER SET IS_SYNC_ML ='Y' WHERE DATA_AUTH = ?";
							ServiceFacade.getDaoSupport().executeSQL(updateSql, new Object[] { n2DataAuth });
							// 部分成功
						} else if (objectResult.get("code").equals("0002")) {
							String okResult = result1.get("list").toString();
							String[] updateResult = okResult.split(",");
							updateSql = "UPDATE T_CO_SUPPLIER SET IS_SYNC_ML ='Y' WHERE DATA_AUTH = ? AND SUPPLIER_CODE IN ("
									+ ArrayKit.join(updateResult, "','") + ")";
							ServiceFacade.getDaoSupport().executeSQL(updateSql, new Object[] { n2DataAuth });
						}
					}
					Date endTime = new Date();
					log.setEndTime(endTime);
					log.setContent("执行批量同步供应商信息成功");
					log.setTookTime(new BigDecimal(endTime.getTime() - startTime.getTime()));
					ServiceFacade.getDaoSupport().insert(log);
				} catch (Exception e) {
					e.printStackTrace();
					Date endTime = new Date();
					log.setEndTime(endTime);
					log.setId(IdKit.fastSimpleUUID());
					log.setContent(e.getMessage());
					log.setTookTime(new BigDecimal(endTime.getTime() - startTime.getTime()));
					//ServiceFacade.getDaoSupport().insert(log);
					continue;
				}
			}

		}

	}

}

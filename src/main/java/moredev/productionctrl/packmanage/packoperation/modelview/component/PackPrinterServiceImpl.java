
package moredev.productionctrl.packmanage.packoperation.modelview.component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.more.fw.sdk.ServiceFacade;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;
import com.more.mes.common.utils.tools.DataUtils;

import moredev.common.cls.BussTemplate;
import moredev.productionctrl.packmanage.packoperation.dao.PackSnInfoDao;
/**
 * 
 * @ClassName: PackPrinterServiceImpl
 * @Description: 包装打印  52d936eb173b418183862ead9e0273ed
 * @author wangxiang
 * @date 2023-03-10 16:58:50
 */
public class PackPrinterServiceImpl implements FuncService
{
	
	private final Log log = LogFactory.getLog(this.getClass());

    @Override
	public <T> T exeFunc(ModelRequestContext context) {
		try {
			Map<String, Object> dataMap = DataUtils.getAddData(context);
			if(dataMap == null ) {
				return (T)Result.fail("必传参数为空"); 
			}
			String boxSn = DataUtils.getMapString(dataMap, "boxSn");// 容器SN
			String packLevel = DataUtils.getMapString(dataMap, "treePackLevel");// 层级
			List<Map<String, Object>> proArr = (List<Map<String, Object>>) dataMap.get("proArr");// 产品信息
			String templateId = DataUtils.getMapString(dataMap, "templateId");// 模板Id
			String printerType = DataUtils.getMapString(dataMap, "printerType");// 打印类型：1.标签打印，2：模板打印
			String templateType = DataUtils.getMapString(dataMap, "templateType");// 模板类型：1.btw打印，2：摩尔打印
			String packWeight = DataUtils.getMapString(dataMap, "packWeight");// 包装重量
			String dataAuth = context.getUserPrincipal().getDataAuth();
			String proSn = "";
			Map<String, Object> infoMap = new HashMap<String, Object>();
			Map<String, Object> resMap = new HashMap<String, Object>();
			List<Map<String, Object>> printList = new ArrayList<Map<String, Object>>();
			List<Map<String, Object>> btwList = new ArrayList<Map<String,Object>>(); //btw模板数据 
			String labelName="";
			BussTemplate bussTemplate = new BussTemplate();
			//修改父级包装总数和重量
			updateWeight(boxSn, packWeight);

			//String labelMd5="";
			if (proArr != null && proArr.size() > 0) {
				for (Map<String, Object> proMsg : proArr) {
					proSn = DataUtils.getMapString(proMsg, "proSn");
					if (templateType.equals("1")) {//btw打印
						Map<String, Object> maps = bussTemplate.getLabelDetailInfo(templateId,proSn, dataAuth, "1",context);
						if (null==maps || maps.isEmpty()) {
							continue;
						}
						//获取btw打印 数据格式
						List<Map<String, Object>> list =(List<Map<String, Object>>) maps.get("resultList");
						if (null!=list && list.size()>0) {
							infoMap = (list).get(0);
							//获取模板名称 和 Md5 担心当前电脑没有当前模板，需要通过当前两个字段 下载模板后在打印模板
							Map<String, Object> labelData = (Map<String, Object>) maps.get("labelData");
							labelName = labelData.get("label_name").toString();
							//labelMd5 = labelData.get("label_md5").toString();
							resMap.put("templateId", templateId);
							resMap.put("packLevel", packLevel);
							btwList.add(infoMap);
						}
					}else {
						infoMap = new PackSnInfoDao().getPrintInfo(templateId, proSn, dataAuth, "1", null,context);
						if (null==infoMap || infoMap.isEmpty()) {
							continue;
						}
						infoMap.put("packLevel", packLevel);
						infoMap.put("isLabel", printerType.equals("1") ? "Y" : "N");
						infoMap.put("templateType", templateType);
						infoMap.put("templateId", templateId);
						printList.add(infoMap);
					}
				}
			} else {
				if (templateType.equals("1")) {//btw打印
					Map<String, Object> maps = bussTemplate.getLabelDetailInfo(templateId,boxSn, dataAuth, "1",context);
					//获取btw打印 数据格式
					List<Map<String, Object>> list =(List<Map<String, Object>>) maps.get("resultList");
					if (null!=list && list.size()>0) {
						//获取模板名称 和 Md5 担心当前电脑没有当前模板，需要通过当前两个字段 下载模板后在打印模板
						Map<String, Object> labelData = (Map<String, Object>) maps.get("labelData");
						labelName = labelData.get("label_name").toString();
						//labelMd5 = labelData.get("label_md5").toString();
						resMap.put("templateId", templateId);
						resMap.put("packLevel", packLevel);
						btwList.add(infoMap);
					}
				}else {
					infoMap = new PackSnInfoDao().getPrintInfo(templateId, boxSn, dataAuth, "1", null,context);
					if (null!=infoMap && !infoMap.isEmpty()) {
						infoMap.put("packLevel", packLevel);
						infoMap.put("isLabel", printerType.equals("1") ? "Y" : "N");
						infoMap.put("templateType", templateType);
						infoMap.put("templateId", templateId);
						printList.add(infoMap);
					}
					
				}
			}


			resMap.put("btwList", btwList);
			resMap.put("printList", printList);
			//resMap.put("labelMd5", labelMd5);
			resMap.put("labelName", labelName);
			if ((null != printList && printList.size() > 0)|| (null != btwList && btwList.size() > 0)) {
				resMap.put("msg", "OK:打印成功");
			} else {
				resMap.put("msg", "NG:未获取到打印信息");
			}
			return DataUtils.CommonData(resMap);
		} catch (Exception e) {
			e.printStackTrace();
			log.error(e);
			return DataUtils.fail("获取打印信息失败" + e.getMessage());
		}
	}


	/**
	 * 林茄玲
	 * 过站成功，更新容器重量
	 * @param boxSn
	 * @return
	 */
	public boolean updateWeight(String boxSn, String packWeight) {
		log.info("林茄玲-更新容器重量:boxSn::" + boxSn);
		String sql = "SELECT parent_sn,container_sn FROM t_pack_container_info WHERE container_sn = ?";
		List<Map<String, Object>> containerList = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{ boxSn });
		if (containerList == null || containerList.size() == 0 ) {
			return false;
		}

		//更新重量
		if ((!"".equals(packWeight))) {
			String sql3 = "UPDATE t_pack_container_info SET pack_weight = ? WHERE container_sn = ?";
			ServiceFacade.getDaoSupport().executeSQL(sql3, new Object[]{packWeight, boxSn});
		}

		return true;
	}
}

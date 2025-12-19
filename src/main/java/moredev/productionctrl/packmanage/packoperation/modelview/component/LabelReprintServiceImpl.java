
package moredev.productionctrl.packmanage.packoperation.modelview.component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.more.fw.sdk.ServiceFacade;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;
import com.more.mes.common.utils.tools.DataUtils;

import moredev.common.cls.BussTemplate;
import moredev.productionctrl.packmanage.packoperation.dao.PackSnInfoDao;
import moredev.productionctrl.packmanage.packoperation.model.entity.PackContainerInfo;
import moredev.productionctrl.packmanage.packoperation.model.entity.PackSnInfo;
import moredev.productionctrl.packmanage.packtacticsset.dao.PackTacticsDao;
import moredev.productionctrl.packmanage.packtacticsset.model.entity.PackTacticsDetail;
/**
 * 
 * @ClassName: LabelReprintServiceImpl
 * @Description: 包装操作--标签补打 
 * @author wangxiang
 * @date 2023-03-01 14:02:24
 * @Description 8f01be8639a844fa9d6e70bbca84ced2   new `cff311ac6332427fabf3251e09a2d8a3
 */
public class LabelReprintServiceImpl  implements FuncService
{ 
	private final Log log = LogFactory.getLog(this.getClass());
    @Override
	public <T> T exeFunc(ModelRequestContext context) {
    	try {
			Map<String, String> dataMap = DataUtils.getDataByWeb(context);
			if(dataMap == null || StringUtils.isBlank(DataUtils.getString(dataMap, "boxSn"))) {
				return (T)Result.fail("必传参数为空");
			}
			String dataAuth = DataUtils.getString(dataMap, "dataAuth");//组织机构
			String boxSn = DataUtils.getString(dataMap, "boxSn");//容器SN
			String packWeight = DataUtils.getString(dataMap, "packWeight");//容器重量
			String printerType = DataUtils.getString(dataMap, "printerType");// 打印类型：1.标签打印，2：模板打印
			String templateType = DataUtils.getString(dataMap, "templateType");// 模板类型：1.btw打印，2：摩尔打印
			//根据容器SN获取容器层级及modelCode
			PackSnInfoDao infoDao = new PackSnInfoDao();
			PackContainerInfo packContainerInfo = infoDao.getBoxSnCapacity(dataAuth, boxSn, null);
			if(packContainerInfo == null || packContainerInfo.getPackLevel() == null) {
				return (T)Result.fail("根据容器SN未查到容器信息或容器层级");
			}
			//修改重量
			String updateSql = "UPDATE t_pack_container_info SET pack_weight = ? where container_sn = ? and data_auth = ?";
			ServiceFacade.getDaoSupport().executeSQL(updateSql, packWeight,boxSn, dataAuth);

			//先查询 产品包装信息表（T_PACK_SN_INFO） 获取物料信息 
			List<PackSnInfo> modelCodeList = infoDao.getPackSnInfoList("'" + boxSn + "'",dataAuth);
			//如果 产品包装信息表（T_PACK_SN_INFO） 未查到物料信息，则查询 产品包装操作记录表（T_PACK_SN_INFO_LOG）
			//销售单关结或手动关结会将 产品包装信息表（T_PACK_SN_INFO） 的数据迁移到  产品包装操作记录表（T_PACK_SN_INFO_LOG）
			if(modelCodeList == null || modelCodeList.size() == 0) {
//				modelCodeList = infoDao.getPackSnInfoLogList("'" + boxSn + "'",dataAuth);

				String sql1 = "SELECT model_code_id,total_pack as pro_qty FROM t_pack_container_info where container_sn = ? and data_auth = ?";
				List<PackContainerInfo> list = ServiceFacade.getDaoSupport().queryForBeanList(sql1, new Object[] {boxSn, dataAuth}, PackContainerInfo.class);
				modelCodeList = new ArrayList<>();
				if(list != null) {
					for(PackContainerInfo container : list) {
						PackSnInfo info = new PackSnInfo();
						info.setModelCodeId(container.getModelCodeId());
						modelCodeList.add(info);
					}
				}

			}
			if(modelCodeList == null || modelCodeList.size() == 0) {
				return (T)Result.fail("根据容器SN未查到物料信息");
			}
			List<String> modelCode = new ArrayList<String>();
			for(PackSnInfo packSnInfo : modelCodeList) {
				modelCode.add(packSnInfo.getModelCodeId());
			}
			String packLevel = packContainerInfo.getPackLevel().toString();
			List<PackTacticsDetail> detaillist = PackTacticsDao.getPackTacticsDetailList(modelCode, packLevel, dataAuth);
			if(detaillist == null || detaillist.size() != 1) {
				return (T)Result.fail("根据容器SN获取模板信息失败");
			}
			//开始打印
			Map<String, Object> resMap = new HashMap<String, Object>();
			Map<String, Object> infoMap = new HashMap<String, Object>();
			List<Map<String, Object>> printList = new ArrayList<Map<String, Object>>();
			List<Map<String, Object>> btwList = new ArrayList<Map<String,Object>>(); //btw模板数据 
			String labelName = "";
			String templateId = detaillist.get(0).getLabelId();
			if (templateType.equals("1")) {//btw打印
				Map<String, Object> maps = new BussTemplate().getLabelDetailInfo(templateId,boxSn, dataAuth, "1",context);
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
			resMap.put("btwList", btwList);
			resMap.put("printList", printList);
			//resMap.put("labelMd5", labelMd5);
			resMap.put("labelName", labelName);
			if ((null != printList && printList.size() > 0)|| (null != btwList && btwList.size() > 0)) {
				resMap.put("msg", "OK:打印成功");
			} else {
				resMap.put("msg", "NG:未获取到打印信息");
			}
			return (T)Result.success(resMap);
		} catch (Exception e) {
			e.printStackTrace();
			log.error(e);
			return (T)Result.fail("标签补打操作失败，失败原因为：" + e.getMessage());
		}
	}
}

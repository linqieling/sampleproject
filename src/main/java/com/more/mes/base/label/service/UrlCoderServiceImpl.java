
package com.more.mes.base.label.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.json.JSONObject;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.mes.base.label.dao.BussTemplateDao;
import com.more.mes.common.utils.tools.DataUtils;

/**
 * @Title 新建模板--将数据轉碼
 * @Description 新建模板--将数据轉碼  
 * @ClassName UrlCoderServiceImpl
 * @Author yuqian
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2022-10-27 yuqian 创建类
 */
public class UrlCoderServiceImpl implements FuncService
{
	private final Log log = LogFactory.getLog(this.getClass());
    @Override
	public <T> T exeFunc(ModelRequestContext context) {
 
		try {
			Map<String, String> dataMap = DataUtils.getDataByWeb(context);
			Map<String, Object> map = new HashMap<String, Object>();
			String id = DataUtils.getString(dataMap, "tId");
			BussTemplateDao bussTemplate = new BussTemplateDao();
			Map<String, Object> labMap = bussTemplate.getLabelcssInfo(id);
			map.put("isDocFlag",labMap.get("is_doc_flag"));
			map.put("labelCss",labMap.get("labelcss") == null ?"":
					SimpleEncryptServiceImpl.encryptCodes(labMap.get("labelcss").toString()));
			List<Map<String, Object>> datasetArr = new ArrayList<Map<String,Object>>();
			Map<String, Object> datasetMap = new HashMap<String, Object>();
			//获取模板数据
			Map<String, Object> tempMap = bussTemplate.getLabelInfo(id);
			//获取数据项
			List<Map<String, Object>> tempList = bussTemplate.getDataItems(id);
			//获取数据
			Map<String, Object> datasourceArr = new HashMap<String, Object>();
			Map<String, Object> datasetInfo = new HashMap<String, Object>();
			
			//新建数据
			Map<String, Object> testMap = new HashMap<String, Object>();
			datasetInfo.put("default", testMap);
			datasetInfo.put("factory", "com.jatools.mireport.SAASDatasetFactory");
			//"default" : {},
			testMap = new HashMap<String, Object>();
			testMap.put("name", "发件人信息");
			testMap.put("path", "jatoolsdata/datasets/ems-master.json");
			datasetInfo.put("master", testMap);
			testMap = new HashMap<String, Object>();
			testMap.put("name", "收件人信息");
			testMap.put("path", "http://...//jatoolsdata/datasets/ems-detail.json");
			datasetInfo.put("detail", testMap);
			datasourceArr.put("dataset", datasetInfo);
			
			
			testMap = new HashMap<String, Object>();
			testMap.put("text-editable", true);
			datasetInfo = new HashMap<String, Object>();
			datasetInfo.put("defaults", testMap);
			List<Map<String, Object>> fieldsList =new ArrayList<Map<String,Object>>();
			
			Map<String, Object> params = new HashMap<String, Object>();
//			params.put("how", "new");
			// 2024年2月2日 ztf 新增edit判断依据labelCss
			if(StrKit.isNotBlank(map.get("labelCss"))) {
				params.put("how", "edit");
			} else {
				params.put("how", "new");
			}
			params.put("did", "1f3e4830cd8ccfa31ec59ed4523b0faa");
			params.put("pid", "14226fffda78bd5211eb3e59fad41d69");
			params.put("tab", "tab7");
			for (Map<String, Object> map2 : tempList) {
				params.put("how", "edit");
				testMap = new HashMap<String, Object>();
				datasetMap.put(map2.get("data_items_name").toString(), map2.get("test_data"));
				//获取数据项的数据源
				List<Map<String, Object>> sourceList =bussTemplate.getMoresource(map2.get("data_items_alias").toString(), id);
				//是否存在数据源
				if (null!=sourceList && sourceList.size()>0) {
					List<Map<String, Object>> moreList = new ArrayList<Map<String,Object>>();
					Map<String, Object> moreMap = new HashMap<String, Object>();
					testMap.put("type", "table");
					testMap.put("dataset", map2.get("data_items_name").toString());
					for (Map<String, Object> map3 : sourceList) {
						moreMap = new HashMap<String, Object>();
						moreMap.put("type", "text");
						moreMap.put("field", map3.get("source_name").toString());
						moreList.add(moreMap);
					}
					testMap.put("fields",moreList);
				}else {
					testMap.put("type", "text");
					testMap.put("field", map2.get("data_items_name").toString());
				}
				fieldsList.add(testMap);
			}
			datasetInfo.put("fields", fieldsList);
			datasourceArr.put("ui",datasetInfo);
			datasetArr.add(datasetMap);
			params.put("tid", id);
			String datasource = new JSONObject(datasourceArr).toString();
			String dataset = new JSONObject(datasetArr).toString();
			map.put("datasource", datasource);
			map.put("dataset", dataset);
			map.put("params", new JSONObject(params).toString());
			map.put("tempMap", tempMap);
			return (T)Result.success(map);
		} catch (Exception e) {
			e.printStackTrace();
			log.error(e);
			return (T)Result.fail("数据转码失败,失败原因为：" + e.getMessage());

		}
	}
}

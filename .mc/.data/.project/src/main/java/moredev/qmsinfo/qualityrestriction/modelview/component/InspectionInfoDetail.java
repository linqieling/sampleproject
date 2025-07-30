
package moredev.qmsinfo.qualityrestriction.modelview.component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.json.JSONObject;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.mes.base.qm.testfile.BussTestFile;

import moredev.qmsinfo.qualityrestriction.dao.InspectionDao;

/**
 * 
 * @ClassName: InspectionInfoDetail
 * @Description: 品质检验单编辑——初始化数据 29069a4685e14335936d85ef1e77be8a
 * @author wangxiang
 * @date 2022-11-04 19:17:41
 */
public class InspectionInfoDetail implements FuncService
{
    @Override
	public <T> T exeFunc(ModelRequestContext context) {
    	
      	HttpServletRequest request = context.getRequest();
    	// 表单数据
		String jsonStr = context.getRequestPostData(request);
		// 参数据校验
		JSONObject jsonObject = null;
		if (!StrKit.isEmpty(jsonStr)) {
			jsonObject = new JSONObject(jsonStr);
		} else {
			return (T) Result.fail("参数不能为空");
		}
    	
    	
		String docNo = jsonObject.optString("docNo");
		//String itemCode = jsonObject.optString("itemCode");
		String itemCodeId =  jsonObject.optString("itemCodeId");
		String testStep = jsonObject.optString("testStep");
		String dataAuth = jsonObject.optString("dataAuth");
        String nowState = jsonObject.optString("nowState");
        String docId = jsonObject.optString("docId");
        //2024.4.19 hesh 修复bug37593
        String itemSn = jsonObject.optString("itemSn");
		if (StrKit.isBlank(dataAuth)) {
			dataAuth = context.getUserPrincipal().getDataAuth();
		}
		Map<String, Object> result = new HashMap<String, Object>();
		try {
			//tab页table数据--1
			List<Map<String, Object>> tagList1 = InspectionDao.getSchemeInfoNew(docId, dataAuth);
			//tab页检验项目信息table数据
			List<Map<String, Object>> testItemList = InspectionDao.getMidItemQtyInfo(docId, dataAuth, itemSn);
			//tab页母本table数据
			List<Map<String, Object>> parentList2 = InspectionDao.getParentInfo(docId, dataAuth,null,null);
			//获取判定结果和自动审核标志
			Map<String, Object> examineMap = InspectionDao.getToExamine(docNo, dataAuth,testStep);
			// tag2检验项目类型
			List<Map<String, Object>> itemTypeList = InspectionDao.getMidItemType(docId, dataAuth);
		
			if (tagList1 != null && !tagList1.isEmpty()) {
				result.put("tagList1", tagList1);
			}
			if (testItemList != null && !testItemList.isEmpty()) {
				result.put("testItemList", testItemList);
			}
			if (parentList2 != null && !parentList2.isEmpty()) {
				result.put("parentList", parentList2);
			}
			if (examineMap != null && !examineMap.isEmpty()) {
				result.put("JUDGE_MODE", examineMap.get("JUDGE_MODE"));
				result.put("AUTO_EXAMINE", examineMap.get("IS_AUTO_AUDIT"));
				result.put("MRB_GEN_TYPE", examineMap.get("MRB_GEN_TYPE"));
			}
            result.put("STATUS", nowState);
			if (itemTypeList != null && !itemTypeList.isEmpty()) {
				result.put("itemTypeList", itemTypeList);
			}
			Map<String, Object> map = BussTestFile.getTestFileInfo(itemCodeId, testStep, dataAuth);
			if ( null!=map  && !map.isEmpty()) {
				result.put("FILE_NAME",map.get("FILE_NAME"));
				result.put("FILE_PATH",map.get("FILE_PATH"));
                result.put("FILE_DISPLAY_NAME",map.get("FILE_DISPLAY_NAME"));
			}
		} catch (Exception e) {
			return(T) Result.fail("获取数据失败"+ e.getMessage());
		}
		return (T) Result.success("获取检验单详情成功",result);
	}
}
 

package moredev.qmsinfo.qualityrestriction.modelview.component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.json.JSONObject;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.NumberKit;
import com.more.fw.common.tools.StrKit;

import moredev.qmsinfo.qualityrestriction.dao.InspectionDao;
import moredev.qmsinfo.qualityrestriction.model.entity.QmInspectInfo;

/**
 * 
 * @ClassName: DelItemInfoInsImpl
 * @Description: 品质检验编辑--删除检验项目
 * @author wangxiang
 * @date 2022-11-23 17:31:55
 */
public class DelItemInfoInsImpl implements FuncService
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
		
		String itemId = jsonObject.optString("testItemSn");
		String docNo = jsonObject.optString("docNo");
		String docId = jsonObject.optString("docId");
		String dataAuth = context.getUserPrincipal().getDataAuth();
		String userId = context.getUserPrincipal().getUserId();
		
		String[] delId = new String[] {} ;
		List<Map<String, Object>> list = new ArrayList<Map<String,Object>>();
		Map<String, Object> reMap = new HashMap<String, Object>();
		
		try {
			if (StrKit.isNotBlank(itemId)) {
				delId=itemId.split(",");
			}
			for (int i = 0; i < delId.length; i++) {
				InspectionDao.delInsMidItems(docId,delId[i], dataAuth);
				InspectionDao.delInsItembyTestSn(docId, delId[i], dataAuth);
			}
			InspectionDao.delInsSchemeItem(docId, dataAuth);
			//InspectionDao.updateParentInfo(docNo, dataAuth);
			//InspectionDao.editInsSchemeNum("0", "0", docNo, dataAuth);
			
			
			//修改检验单信息
            
			Map<String, Object> resMap = InspectionDao.getDocQtyMap(docNo, dataAuth);
			QmInspectInfo inspectInfo = new QmInspectInfo();
			inspectInfo.setDataAuth(dataAuth);
			inspectInfo.setDocNo(docNo);
			inspectInfo.setEditUser(userId);
			inspectInfo.setEditTime(DateKit.currentTime());
			inspectInfo.setErrorQty(NumberKit.toBigDecimal(StrKit.toString(resMap.get("maxErrorQty")==null?"0":resMap.get("maxErrorQty"))));
			inspectInfo.setRealQty(NumberKit.toBigDecimal(StrKit.toString(resMap.get("maxTestQty")==null?"0":resMap.get("maxTestQty"))));
			InspectionDao.editInspectInfo(inspectInfo);
            InspectionDao.getSchemeInfoSub(docNo,dataAuth,userId,docId);
            
            String maxDocQty = InspectionDao.getMaxDocQty(docNo, dataAuth,docId); 
			//reMap.put("maxErrorQty", resMap.get("maxErrorQty"));
			//reMap.put("maxTestQty", resMap.get("maxTestQty"));
			//reMap.put("maxDocQty", maxDocQty);
			reMap.put("result", "OK"); 
			
			
			return  (T) Result.success(reMap);
		} catch (Exception e) {
			return (T) Result.fail("删除失败"+e.getMessage());
		}
	}
}

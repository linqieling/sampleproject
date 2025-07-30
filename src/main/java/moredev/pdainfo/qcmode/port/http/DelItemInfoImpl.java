
package moredev.pdainfo.qcmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.i18n.MessageSource;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.NumberKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import moredev.common.cls.commonmode.CommonMethod;
import moredev.qmsinfo.qualityrestriction.dao.InspectionDao;
import moredev.qmsinfo.qualityrestriction.model.entity.QmInspectInfo;
import moredev.qmsinfo.qualityrestriction.model.entity.QmInspectItemTestValue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.Gson;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.http.IHttpService;

/**
 *
 * 删除检验项目
 * @author 李长斌
 * 2024-11-22
 */
public class DelItemInfoImpl implements IHttpService<Object> {

	private static final Logger logger = LoggerFactory.getLogger(DelItemInfoImpl.class);
	private DaoSupport daoSupport = ServiceFacade.getDaoSupport();

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		String url = context.getRequest().getRequestURI();
		String ip = context.getRequest().getRemoteHost();
		int port = context.getRequest().getRemotePort();
		HttpServletRequest request = context.getRequest();
		String requestInfo=CommonMethod.paramsString(request);
		
		MessageSource source = ServiceFacade.getMessageSource();
		// 用户名
		String name = context.getRequest().getParameter("name");
		// 语言
		String languageType = context.getRequest().getParameter("languageType");
		// 组织机构
		String dataAuth = context.getRequest().getParameter("dataAuth");
		// 用户ID
		String userId = context.getRequest().getParameter("userId");
		// 检验单号ID 275441e849862719e0637c02a0be280c
		String docId = context.getRequest().getParameter("docId");
		// 检验单号 JYDH-20240911001-1
		String docNo = context.getRequest().getParameter("docNo");
		// 检验项目SN IQC002
		String testItemSn = context.getRequest().getParameter("testItemSn");
		
		String[] delId = new String[] {} ;
		List<Map<String, Object>> list = new ArrayList<Map<String,Object>>();
		Map<String, Object> reMap = new HashMap<String, Object>();
		
		try {
			if (StrKit.isNotBlank(testItemSn)) {
				delId=testItemSn.split(",");
			}
			for (int i = 0; i < delId.length; i++) {
				InspectionDao.delInsMidItems(docId,delId[i], dataAuth);
				InspectionDao.delInsItembyTestSn(docId, delId[i], dataAuth);
				IWrapper<QmInspectItemTestValue> qIWrapper = WrapperBuilder.create(QmInspectItemTestValue.class);
				qIWrapper.eq(QmInspectItemTestValue::getDataAuth, dataAuth)
				.eq(QmInspectItemTestValue::getDocId, docId)
				.eq(QmInspectItemTestValue::getItemId, delId[i]);
				List<QmInspectItemTestValue> qmInspectItemTestValues = daoSupport.queryForBeanList(qIWrapper);
				if (qmInspectItemTestValues.size() >0) {
					daoSupport.deleteBatch(qmInspectItemTestValues);
				}
			}
			InspectionDao.delInsSchemeItem(docId, dataAuth);
			
			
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
			
//			CommonMethod.addLogForPost(url, ip, port, requestInfo,
//					new Gson().toJson(Result.success(map)), request);
			HashMap<String, Object> map = new HashMap<String, Object>(16);
			map.put("contents", reMap);
			return  Result.success(reMap);
		} catch (Exception e) {
			logger.error("删除检验项目失败",e);
			return Result.fail(ServiceFacade.getMessageSource().getProText("删除失败", "default_module")+e.getMessage());
		}
		
	}

}

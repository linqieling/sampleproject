
package moredev.qmsinfo.qualityrestriction.modelview.component;

import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import moredev.wmsinfo.receivemanagement.model.entity.WmsReceiveDoc;
import org.json.JSONObject;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.common.utils.foundation.CommonMethod;

import moredev.qmsinfo.qualityrestriction.dao.InspectionDao;
import moredev.qmsinfo.qualityrestriction.model.entity.QmInspectInfo;

/**
 * 
 * @ClassName: EditInsCompletedImpl
 * @Description:品质检验编辑--送检完成 bd479480f46f4a41a4014f12f1b97cd3
 * @author wangxiang
 * @date 2022-11-15 16:10:09
 */
public class EditInsCompletedImpl  implements FuncService
{
	private final DaoSupport daoSupport = ServiceFacade.getDaoSupport();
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
			return (T) Result.fail(ServiceFacade.getMessageSource().getProText("参数不能为空","default_module"));
		}
		
		//检验单主键id
		String id = jsonObject.optString("id");
		
//		String docNo = jsonObject.optString("docNo");
		String dataAuth = context.getUserPrincipal().getDataAuth();
		String userId = context.getUserPrincipal().getUserId();
		
		QmInspectInfo inspectInfo = InspectionDao.queryCurrentInspectInfoById(id);
		
		if(inspectInfo!=null) {
			//已审核 或者已经撤销
			if(!"1".equals(inspectInfo.getStatus())) {
				return	(T) Result.fail(ServiceFacade.getMessageSource().getProText("不是送检中的检验单","default_module"));
			}
		}else {
			return	(T) Result.fail(ServiceFacade.getMessageSource().getProText("获取检验单据失败","default_module"));
		}
		
		try {
			if (inspectInfo.getDocType().equals("3")) {//是否为库存复检
				List<Map<String, Object>> parList = CommonMethod.getParameterInfo("QM008", dataAuth);
				if(parList.size()>0) {
					String lValue = parList.get(0).get("VR_VALUE").toString();
					if(lValue.equals("1")) {
						List<Map<String, Object>> list = InspectionDao.getRecheckDetailByDocNo(inspectInfo.getDocNo(), dataAuth, id);
						for (Map<String, Object> map : list) {
							String outTimeString = String.valueOf(map.get("OUT_TIME"));
							if(!StrKit.isNotBlank(outTimeString) || outTimeString.equals("null")) {
								return (T) Result.fail(ServiceFacade.getMessageSource().getProText("该单据中有物料未进行复检出库操作","default_module"));
							}
						}
					}
				}
			}
			String connectDoc = inspectInfo.getConnectDoc();//获取关联单号
			IWrapper<WmsReceiveDoc> query = WrapperBuilder.create(WmsReceiveDoc.class);
			query.eq(WmsReceiveDoc::getDocNo,connectDoc);
			query.eq(WmsReceiveDoc::getDocType,"DJ02");
			WmsReceiveDoc wmsReceiveDoc = daoSupport.find(query);//获取对应的领料单
			if(wmsReceiveDoc!=null){
				wmsReceiveDoc.setInspectionstatus("2");//修改检验状态为部分检验
				daoSupport.update(wmsReceiveDoc);
			}
  
//			QmInspectInfo inspectInfo =  new QmInspectInfo();
			inspectInfo.setDocNo(inspectInfo.getDocNo());
//			inspectInfo.setId(id);
			inspectInfo.setDataAuth(dataAuth);
			inspectInfo.setStatus("2");
			inspectInfo.setSendEndTime(DateKit.currentTime());
			inspectInfo.setSendUser(userId);
			inspectInfo.setEditUser(userId);
			inspectInfo.setEditTime(DateKit.currentTime());
			InspectionDao.editInsStatusById(inspectInfo,userId);
			
			InspectionDao.updateStockForSecond(userId, "", "N", dataAuth, id);

			
		} catch (Exception e) {
			return (T) Result.fail(ServiceFacade.getMessageSource().getProText("送检失败：","default_module")+e.getMessage());
		}
		return (T) Result.success(ServiceFacade.getMessageSource().getProText("送检完成","default_module"));
	}
}

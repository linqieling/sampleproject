
package moredev.qmsinfo.qualityrestriction.modelview.component;

import javax.servlet.http.HttpServletRequest;

import org.json.JSONObject;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.qmsinfo.qualityrestriction.dao.InspectionDao;
import moredev.qmsinfo.qualityrestriction.model.entity.QmInspectParentInfo;

/**
 * 
 * @ClassName: SaveFilterInfoImpl
 * @Description: 品质检验筛选 - 筛选保存 1515adbf91664160a97c63fa20f1630f
 * @author wangxiang
 * @date 2022-11-16 19:11:53
 */
public class SaveFilterInfoImpl implements FuncService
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
		
		String dataAuth = context.getUserPrincipal().getDataAuth();
		String userId = context.getUserPrincipal().getUserId();
		String docNo = jsonObject.optString("docNo");
		String sId = jsonObject.optString("sId");
		String docId = jsonObject.optString("docId");
		String item = jsonObject.optString("item");
		String[] sels = sId.split(",");
		String[] itemSn = item.split(",");
		//数据库事务
		JdbcTransactionManager transactionManager =ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		try {
			transactionStatus = transactionManager.getTransaction();
			QmInspectParentInfo insParentInfo = new QmInspectParentInfo();
			insParentInfo.setDocId(docId);
			insParentInfo.setDataAuth(dataAuth);
			insParentInfo.setHandle("1");
			insParentInfo.setCreateTime(DateKit.currentTime());
			insParentInfo.setCreateUser(userId);
			insParentInfo.setEditTime(DateKit.currentTime());
			insParentInfo.setEditUser(userId);
			
			for (int i = 0; i < sels.length; i++) {
				insParentInfo.setId(sels[i]);
				InspectionDao.editParentById(insParentInfo);
				InspectionDao.editStockInspectFlag(itemSn[i],dataAuth);
				InspectionDao.editOfflineTestStatus(itemSn[i], "0", dataAuth, userId);
			}
			InspectionDao.editWmsDocType(docId, dataAuth, itemSn);
			//事务提交
			transactionManager.commit(transactionStatus);
			return (T) Result.success(ServiceFacade.getMessageSource().getProText("筛选成功", "default_module"));
			
		} catch (Exception e) {
			//事务回滚
			transactionManager.rollback(transactionStatus);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("筛选失败", "default_module"));
		}
	}
}

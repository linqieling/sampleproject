
package moredev.qmsinfo.qualityrestriction.modelview.component;

import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.NumberKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.qm.mrb.info.BussMrbInfo;

import moredev.productionctrl.productioncontrol.reworkmanage.dao.BussRework;
import moredev.productionctrl.productioncontrol.reworkmanage.model.entity.ReworkDetail;
import moredev.productionctrl.productioncontrol.reworkmanage.model.entity.ReworkInfo;
import moredev.qmsinfo.qualityrestriction.dao.BussFAIInspection;
import moredev.qmsinfo.qualityrestriction.dao.InspectionDao;
import moredev.qmsinfo.qualityrestriction.model.entity.QmInspectInfo;
import net.bytebuddy.asm.Advice.This;
/**
 * @Title 批退回流保存
 * @Description 批退回流保存 ece839087f0f473e86b48ea8ff154dfe
 * @ClassName SaveInspectBackInfo
 * @Author wangxiang
 * @ChangeLog: 2023-02-08 19:17 创建类
 * 
 */
public class SaveInspectBackInfoImpl implements FuncService
{
	private Logger logging = LoggerFactory.getLogger(This.class);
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
		String docId = jsonObject.optString("docId");
		String groupCode = jsonObject.optString("groupId");
		String handleType = jsonObject.optString("handleType");
//		String iframeId = jsonObject.optString("iframeId");
		
		String dataAuth = context.getUserPrincipal().getDataAuth();
		String userId = context.getUserPrincipal().getUserId();
		
		// 数据库事务
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		try {
			transactionStatus = transactionManager.getTransaction();
			
            if(StrKit.isNotBlank(groupCode)) {//FQC批退回流
              QmInspectInfo inspectInfo = new QmInspectInfo();
              inspectInfo.setDataAuth(dataAuth);
              inspectInfo.setDocNo(docNo);
              inspectInfo.setStatus("7");
              inspectInfo.setEditTime(DateKit.currentTime());
              inspectInfo.setEditUser(userId);
              InspectionDao.editInspectStatus(inspectInfo);

              BussMrbInfo.editInspectionparent(docId, dataAuth,"2", userId);

              List<Map<String, Object>> selList = InspectionDao.selInsItemSnByNo(docId, dataAuth,"","","");
              for (int j = 0; j < selList.size(); j++) {
                  BussFAIInspection.editTrackingNextGroup(StrKit.toString(selList.get(j).get("ITEM_SN")), dataAuth, groupCode, null, userId);
                  InspectionDao.editEndRoute(dataAuth, StrKit.toString(selList.get(j).get("ITEM_SN")));
              }
			}else if (StrKit.isNotBlank(handleType)) {//OQC批退
				logging.error("==========docId==========" + docId);
				List<Map<String, Object>> itemSnList =InspectionDao.getParentInfoNoHandele(docId, dataAuth);
				//从出库单删除，未筛选的变成不良品  母本处理方式为拒收
				if (itemSnList!=null && itemSnList.size()>0) {
					for (int i = 0; i < itemSnList.size(); i++) {
						//变成不良品 
						String itemSn = StrKit.toString(itemSnList.get(i).get("ITEM_SN"));
						//InspectionDao.editParentResultBySn(modelAction.getUser().getId(), dataAuth, itemSn);
						InspectionDao.editStockForErrorBySn(userId, dataAuth, itemSn);
					}
                    if (handleType.equals("2")) {
						//未筛选的SN 处理方式改为拒收 
                    	logging.error("==========itemSnList.get(0).get(\"ITEM_SN\")==========" + itemSnList.get(0).get("ITEM_SN"));
                    	logging.error("==========dataAuth==========" + dataAuth);
                    	Map<String, Object> trackMap = InspectionDao.getTrackingInfo(StrKit.toString(itemSnList.get(0).get("ITEM_SN")), dataAuth);
						InspectionDao.editInspectionparentNoHandle(docId, dataAuth, "2",userId);
						//生成返工单号
						String reworkMo=BussRework.getReworkNo(dataAuth);
						String reworkId = IdKit.fastSimpleUUID();
						ReworkInfo reworkInfo = new ReworkInfo();
						reworkInfo.setCreateUser(userId);
						reworkInfo.setCreateTime(DateKit.currentTime());
						reworkInfo.setDataAuth(dataAuth);
						reworkInfo.setDocNo(reworkMo);
						reworkInfo.setId(reworkId);
						reworkInfo.setIsNoRework("N");
						reworkInfo.setMemo("OQC检验拒收返工");
						if(null == trackMap) {
							reworkInfo.setModelCodeId(StrKit.toString(itemSnList.get(0).get("MODEL_CODE_ID")));
						}else {
							reworkInfo.setModelCodeId(StrKit.toString(trackMap.get("MODEL_CODE_ID")));
						}
						
						reworkInfo.setReworkType("2");
						reworkInfo.setStatus("2");
						BussRework.saveRework(reworkInfo);
						for (int i = 0; i < itemSnList.size(); i++) {
							Map<String, Object> trackInfo = InspectionDao.getTrackingInfo(StrKit.toString(itemSnList.get(i).get("ITEM_SN")), dataAuth);
							ReworkDetail reworkDetail = new ReworkDetail();
							reworkDetail.setCreateUser(userId);
							reworkDetail.setCreateTime(DateKit.currentTime());
							reworkDetail.setDataAuth(dataAuth);
							reworkDetail.setId(IdKit.fastSimpleUUID());
							if(null != trackInfo) {
								reworkDetail.setErrorFlag(StrKit.toString(trackInfo.get("ERROR_FLAG")));
								reworkDetail.setGroupName(StrKit.toString(trackInfo.get("GROUP_CODE")));
								reworkDetail.setLotNo(StrKit.toString(trackInfo.get("PRO_LOT")));
								reworkDetail.setMoNumber(StrKit.toString(trackInfo.get("MO_NUMBER")));
								reworkDetail.setProQty(NumberKit.toBigDecimal(StrKit.toString(trackInfo.get("PRO_QTY"))));
								reworkDetail.setProSn(StrKit.toString(trackInfo.get("PRO_SN")));
							}else {
								reworkDetail.setProSn(StrKit.toString(itemSnList.get(i).get("ITEM_SN")));
								reworkDetail.setErrorFlag("1");
							}
							
							reworkDetail.setReworkId(reworkId);
							reworkDetail.setStatus("1");
							BussRework.saveReworkDetail(reworkDetail);
						}
					}
				}
				//未筛选的SN 处理方式改为拒收 
				//InspectionDao.editInspectionparentNoHandle(docNo, dataAuth, "2", modelAction.getUser().getId());
				//删除出库单详情数据
				//InspectionDao.editOutStockError(docNo, dataAuth);
				InspectionDao.editOutStockError(docId, dataAuth);
				InspectionDao.editInspectDocStatuts(docId, userId, "7");
			}
        	// 事务提交
			transactionManager.commit(transactionStatus);
			return  (T) Result.success(ServiceFacade.getMessageSource().getProText("批退成功", "default_module"));
		} catch (Exception e) {
			logging.error("SaveInspectBackInfoImpl:" + this.getClass(), e);
			// 事务回滚
			transactionManager.rollback(transactionStatus);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), e.getMessage());
		}
	}
}

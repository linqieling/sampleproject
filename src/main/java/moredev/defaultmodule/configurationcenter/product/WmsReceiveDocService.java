package moredev.defaultmodule.configurationcenter.product;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.more.buss.db.doctype.WmsDocDispatchType;
import com.more.buss.db.doctype.WmsDocType;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.wms.doctype.BussDocType;
import com.more.mes.base.wms.receive.BussReceive;

import moredev.wmsinfo.receivemanagement.model.entity.WmsReceiveDoc;

/**
 * @ClassName  成品客退业务类
 * @Description: ...TODO
 * @version v1.0
 * @author lgh
 * @date 2022年11月15日
 */
public class WmsReceiveDocService {
    WmsReceiveDocBuss wmsReceiveDocBuss=new WmsReceiveDocBuss();
	public Object getReturnProductState(Map<String, Object> map, UserPrincipal userPrincipal) {
		// TODO Auto-generated method stub
		WmsReceiveDoc wmsReceiveDoc;
		try {
			String id = StrKit.toString(map.get("ID"));
			 wmsReceiveDoc=ServiceFacade.getDaoSupport().find(id, WmsReceiveDoc.class);
		} catch (Exception e) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("获取成品客退状态失败", "default_module"));
		}
		return wmsReceiveDoc;	   
	}
	

	/**@Description: TODO 成品退客关结
	 * @param map
	 * @param userPrincipal
	 * @return
	 * @return Object
	 * @version v1.0
	 * @author lgh
	 * @date 2022年11月9日 
	 */
	public Object closeFinPoCusReturnDoc(Map<String, Object> map, UserPrincipal userPrincipal) {
		//数据库事务
		JdbcTransactionManager transactionManager =ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		//权限
		String isHandover = "N";//交接标志
		String isSample = "N";//检验标志
		List<WmsDocDispatchType> disList = new ArrayList<WmsDocDispatchType>(); // 收发类型是否交接
		List<WmsDocType> dList =  new ArrayList<WmsDocType>(); // 单据类型是否交接
		try {
			String id =StrKit.toString(map.get("ID"));
			transactionStatus = transactionManager.getTransaction();
			//获取当前入库单
			WmsReceiveDoc doc = BussReceive.getWmsReceiveDocById(id);
			if (!userPrincipal.getDataAuth().equals(doc.getDataAuth())) {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("组织机构不同，不允许关结", "default_module")); 
			}
			if("3".equals(doc.getDocStatus())) {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("入库单已关结", "default_module")); 
			}
			String dispatchSn = doc.getDispatchSn();//收发类型
			String docType = doc.getDocType();//单据类型交接
			
			if(StrKit.isNotBlank(dispatchSn)) {//有收发类型
				disList = BussDocType.getIsHandover(dispatchSn, userPrincipal.getDataAuth());//是否收发类型交接
				if (disList != null && disList.size() > 0) {
					if (StrKit.isNotBlank(disList.get(0).getIsHandover()) && 
							disList.get(0).getIsHandover().equals("Y")) {
						isHandover = "Y";
					}
				}
				
			}else {//无收发类型
				dList = BussDocType.getDocIsHandover(dispatchSn, userPrincipal.getDataAuth());//是否单据类型交接
				if (dList != null && dList.size() > 0) {
					if (StrKit.isNotBlank(dList.get(0).getIsHandover()) && 
							dList.get(0).getIsHandover().equals("Y")) {
						isHandover = "Y";
					}
				}		
			}
			if("Y".equals(isHandover)) {//如需交接
				//判断入库单是否完成交接（总物料SN数量是否都交接）
				if(!BussReceive.receiveisHandover(id)) {
					throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("物料未交接，不允许关结", "default_module")); 
				}
			}
			if( BussReceive.getDocIsInspectDispatch(doc.getDocNo(), userPrincipal.getDataAuth())) {//根据收发获取检验标志
				isSample="Y";
			}else {
				if(BussReceive.getDocIsInspect(doc.getDocNo(), userPrincipal.getDataAuth())) {//根据单据类型获取检验标志
					isSample="Y";
				}
			}
			if("Y".equals(isSample)) {
				int count = BussReceive.checkIsInspectFinish(doc.getDocNo(), userPrincipal.getDataAuth());
				if(count != 0) {
					throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("物料未检验完成,不允许关结", "default_module")); 
				}
			}
			//关结操作
			BussReceive.closePoReceive(doc.getId(), userPrincipal.getDataAuth());
			//入库关结
			// BussWmsStock.updateReceiveSoctInfoStatus(doc.getDocNo(),userPrincipal.getDataAuth(),
			// "2");
			//事务提交
			transactionManager.commit(transactionStatus);
		} catch (Exception e) {
			//事务回滚
			transactionManager.rollback(transactionStatus);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),e.toString());
		}
		return Result.success("关结成功");
	}

}

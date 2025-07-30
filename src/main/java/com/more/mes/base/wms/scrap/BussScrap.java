package com.more.mes.base.wms.scrap;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;

import com.more.buss.db.stockmateria.WmsStockInfo;
import com.more.buss.db.wms.scrap.ScrapDetail;
import com.more.buss.db.wms.scrap.ScrapDoc;
import com.more.buss.db.wms.scrap.vo.ScrapDetailVo;
import com.more.buss.db.wmsinfo.inventory.WmsMsdTaskLog;
import com.more.fw.api.common.AppToolService;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.CollKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import moredev.wmsinfo.msdmanagement.model.entity.WmsMsdInfo;

/**
 * 
 * @ClassName: BussScrap
 * @Description: 报废管理业务类
 * @author wangxiang
 * @date 2022-10-27 04:44:52
 */
public class BussScrap {

	private static final Logger LOGGER = LoggerFactory.getLogger(BussScrap.class);
	
	
	/**
	 * 
	 * @MethodName: GetScrapDocInfo
	 * @Description: 根据主键ID获取报废单
	 * @author wangxiang
	 * @param id
	 * @return ScrapDoc
	 * @date 2022-10-27 04:47:15
	 */
	public static ScrapDoc GetScrapDocInfo(String id) {
		
		return  ServiceFacade.getDaoSupport() .find(id, ScrapDoc.class);
	}

	/**
	 * 
	 * @MethodName: UpdateScrapDocInfo
	 * @Description: 更新报废单信息
	 * @author wangxiang
	 * @param doc void
	 * @date 2022-10-27 04:57:54
	 */
	public static void UpdateScrapDocInfo(ScrapDoc doc) {
		 ServiceFacade.getDaoSupport() .update(doc);
	}

	/**
	 * 
	 * @MethodName: getScrapDetailList
	 * @Description: 获取报废单明细
	 * @author wangxiang
	 * @param docId
	 * @return List<ScrapDetail>
	 * @date 2022-10-27 06:20:26
	 */
	public static List<ScrapDetail> getScrapDetailList(String docId) {
		
		return  ServiceFacade.getDaoSupport() .queryForBeanList(" select * from t_wms_scrap_detail where doc_id = ? ",
				new Object[] { docId }, ScrapDetail.class);
	
	}

	/**
	 * 
	 * @Description:更新报废详情信息状态
	 * @author hqj
	 * @date 2023年1月13日 上午9:38:10
	 * @param itemSnList
	 * @param dataAuth
	 * @param status
	 */
	public void updateScrapDtStatus(List<String> itemSnList, String dataAuth, String status) {
		if (CollKit.isEmpty(itemSnList)) {
			return;
		}
		IWrapper<WmsStockInfo> wmsStockInfoWrapper = WrapperBuilder.create(WmsStockInfo.class);
		wmsStockInfoWrapper.in(WmsStockInfo::getItemSn, itemSnList)
				.eq(WmsStockInfo::getDataAuth, dataAuth);
		WmsStockInfo wmsStockInfo = new WmsStockInfo();
		wmsStockInfo.setStatus(status);
		 ServiceFacade.getDaoSupport() .update(wmsStockInfo, true, wmsStockInfoWrapper);
	}

	/**
	 * 
	 * @Description:更新MSD信息状态
	 * @author hqj
	 * @date 2023年1月13日 上午9:37:34
	 * @param itemSnList
	 * @param scrapDoc
	 * @param userPrincipal
	 * @param status
	 */
	public void updateMsdInfoStatus(List<String> itemSnList, ScrapDoc scrapDoc, UserPrincipal userPrincipal,
			String status) {
		if (CollKit.isEmpty(itemSnList)) {
			return;
		}
		IWrapper<WmsMsdInfo> msdWrapper = WrapperBuilder.create(WmsMsdInfo.class);
		msdWrapper.in(WmsMsdInfo::getItemSn, itemSnList).eq(WmsMsdInfo::getDataAuth, scrapDoc.getDataAuth());
		WmsMsdInfo wmsMsdInfo = new WmsMsdInfo();
		wmsMsdInfo.setStatus(status);
		 ServiceFacade.getDaoSupport() .update(wmsMsdInfo, true, msdWrapper);
		List<WmsMsdInfo> wmsMsdInfos =  ServiceFacade.getDaoSupport() .queryForBeanList(msdWrapper);
		AppToolService appToolService = ServiceFacade.getAppToolService();
		for (int i = 0; i < wmsMsdInfos.size(); i++) {
			WmsMsdInfo tempWmsMsdInfo = wmsMsdInfos.get(i);
			WmsMsdTaskLog wmsMsdTaskLog = new WmsMsdTaskLog();
			BeanUtils.copyProperties(tempWmsMsdInfo, wmsMsdTaskLog);
			wmsMsdTaskLog.setId(IdKit.simpleUUID());
			appToolService.addSysDefCol(wmsMsdTaskLog, userPrincipal);
			wmsMsdTaskLog.setWorkArea(scrapDoc.getWhId());
			wmsMsdTaskLog.setStatus(status);
			 ServiceFacade.getDaoSupport() .insert(wmsMsdTaskLog);
		}
	}

	/**
	 * 
	 * @Description:获取报废详情对象
	 * @author hqj
	 * @date 2023年1月13日 上午9:37:09
	 * @param id
	 * @return
	 */
	public static ScrapDetail getScrapDetailById(String id) {
		ScrapDetail scrapDetail =  ServiceFacade.getDaoSupport() .find(id, ScrapDetail.class);
		return scrapDetail;
	}

	/**
	 * 
	 * @Description:更新库存中的仓库信息
	 * @author hqj
	 * @date 2023年1月13日 上午9:36:41
	 * @param scrapDetailList
	 * @param whId
	 */
	public static void updateWmsStockWhId(List<ScrapDetail> scrapDetailList, String whId) {
		List<Object[]> paramsList = new ArrayList<Object[]>();
		for (int i = 0; i < scrapDetailList.size(); i++) {
			List<String> paramList = new ArrayList<String>();
			ScrapDetail scrapDetail = scrapDetailList.get(i);
			paramList.add("11");
			paramList.add(whId);
			paramList.add(scrapDetail.getDataAuth());
			paramList.add(scrapDetail.getItemSn());
			paramsList.add(paramList.toArray());
		}
		String sql = "UPDATE T_WMS_STOCK_INFO SET STATUS = ? , WH_ID = ? , DISTRICT_ID = NULL , STORAGE_ID = NULL WHERE DATA_AUTH = ? AND ITEM_SN = ? ";
		 ServiceFacade.getDaoSupport() .executeBatch(sql, paramsList);
	}

	/**
	 * 
	 * @Description:获取报废详情业务信息
	 * @author hqj
	 * @date 2023年1月13日 上午9:36:25
	 * @param id
	 * @return
	 */
	public static List<ScrapDetailVo> GetScrapDetailVoList(String id) {
		String sql = "SELECT T.*,T1.AREA_NAME,T2.ITEM_CODE,T2.ITEM_NAME,T2.ITEM_SPEC FROM T_WMS_SCRAP_DETAIL T"
				+ " LEFT JOIN T_WMS_AREA T1 ON T.WH_ID = T1.ID"
				+ " LEFT JOIN T_CO_ITEM T2 ON T.ITEM_CODE_ID = T2.ID"
				+ " WHERE DOC_ID = ?";
		List<ScrapDetailVo> scrapDetailVoList =  ServiceFacade.getDaoSupport() .queryForBeanList(sql, new Object[] { id },
				ScrapDetailVo.class);
		return scrapDetailVoList;
	}
	
	/**
	 * 
	 * @MethodName: saveScrapDoc
	 * @Description: 新增报废管理
	 * @author wangxiang
	 * @param doc
	 * @param scrapDetailList void
	 * @date 2023-02-07 16:00:49
	 */
	public static void saveScrapDoc(ScrapDoc doc,List<ScrapDetail> scrapDetailList) {
		
		ServiceFacade.getDaoSupport().insert(doc);
		ServiceFacade.getDaoSupport().insert(scrapDetailList.toArray());
		
	}
}

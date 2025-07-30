package com.more.mes.base.materialinfo;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.buss.db.materialinfo.CoBom;
import com.more.buss.db.substitute.CoItemReplace;
import com.more.fw.api.buss.orm.model.BaseDomain;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import com.more.mes.base.materialinfo.vo.CoBomDetailVo;
import com.more.mes.base.materialinfo.vo.CoBomVo;
import com.more.mes.util.db.DBUtil;
import com.more.mes.util.log.SysLogUtil;

import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItem;
import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItemExtend;

/**
 * 
 * @ClassName: BussMaterialInfo
 * @Description: 物料信息数据操作类
 * @author hqj
 * @date 2022-08-17
 */
public class BussMaterialInfo {
	private static final Logger LOGGER = LoggerFactory.getLogger(BussMaterialInfo.class);
	/**
	 * 物料编号唯一性校验（关联组织机构）
	 * @param itemCode 物料编号
	 * @param dataAuth 组织机构
	 */
	public void isExistCode (String itemCode,String dataAuth,String material_type,String item_spec) {
		String sql = "SELECT COUNT(1) FROM T_CO_ITEM T WHERE T.ITEM_CODE = ? AND T.DATA_AUTH = ? AND IS_DEL ='N'";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		if("2".equals(material_type)) {
			checkItemSpec(itemCode, dataAuth, item_spec);
		}else {
			
			int count = daoSupport.queryForInt(sql, new Object[] { itemCode, dataAuth }); // 查询数量
			if(count > 0 ) {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getProText("同一组织机构下物料料号不允许相同", "default_module"));
			}
		}
		
	}



	public static void checkItemSpec(String itemCode, String dataAuth, String item_spec) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String sql;
		sql = "SELECT COUNT(1) FROM T_CO_ITEM T WHERE T.ITEM_CODE = ? AND T.DATA_AUTH = ? AND ITEM_SPEC = ? AND MATERIAL_TYPE = ? AND IS_DEL ='N'";
		int count = daoSupport.queryForInt(sql, new Object[] { itemCode, dataAuth, item_spec,"2"}); // 查询同规格下是否存在相同物料料号
		if(count > 0) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("同一组织机构下,物料类型为规格物料时，不允许存在同规格的相同物料料号", "default_module"));
		}
		sql = "SELECT COUNT(1) FROM T_CO_ITEM T WHERE T.ITEM_CODE = ? AND T.DATA_AUTH = ? AND MATERIAL_TYPE != ?  AND IS_DEL ='N'";
		count = daoSupport.queryForInt(sql, new Object[] { itemCode, dataAuth,"2"});
		if(count > 0) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("同一组织机构下,物料类型为规格物料时，不允许与物料类型不为规格物料的其余物料存在相同物料料号", "default_module"));
		}
	}
	
	
	
	/**
	 * 判断参数大小，确保不产生逻辑性错误；
	 * 当前校验：
	 * 1. 最大安全库存不可小于最小安全库存（允许相等）
	 * 2. LCR上限值、LCR下限值、LCR标准值应满足 上限值>标准值>下限值（允许相等）
	 * @param ci
	 */
	public void compareParam(CoItemExtend cie) {
		BigDecimal maxStock = cie.getMaxStock(); // 最大安全库存
		BigDecimal minStock = cie.getMinStock(); // 最小安全库存
		if (null != maxStock && null != minStock && maxStock.compareTo(minStock) < 0) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("最大安全库存不可小于最小安全库存", "default_module"));
		}

		String isLcr = cie.getIsLcr();// 是否LCR测试

		// isLcr 为Y时 ，认为 lcrMax、lcrMin、lcrStand 不为空 则需要满足 lcrMin <lcrStand<lcrMax
		if (isLcr.equals("Y")) {
			BigDecimal lcrMax = cie.getLcrMax(); // LCR上限值
			BigDecimal lcrMin = cie.getLcrMin(); // LCR下限值
			BigDecimal lcrStand = cie.getLcrStand(); // LCR 标准值
			if (lcrStand.compareTo(lcrMin) < 0 || lcrMax.compareTo(lcrStand) < 0 || lcrMax.compareTo(lcrMin) < 0) {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getProText("LCR上限值、LCR下限值、LCR标准值应满足 上限值>=标准值>=下限值", "default_module"));
			}
		}
	}
	
	/**
	 *	
	 * @Description: 物料信息保存及日志写入方法
	 * @author hqj
	 * @date 2022年8月18日 上午10:14:47
	 * @param userPrincipal
	 * @param ci
	 */
	@Deprecated
	public void saveAndLog(UserPrincipal userPrincipal, BaseDomain ci) {
		// TODO Auto-generated method stub
		DaoSupport daoSupport = ServiceFacade.getDaoSupport(); 
		
//		ci.setId(IdKit.simpleUUID());
		try {
			BaseDomain insert = daoSupport.insert(ci);
			String id = insert.getId();
			if(null == id || id.equals("")) {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getProText("返回对象ID为空", "default_module"));
			}
			
//			String json = JsonKit.toJson(insert);
			SysLogUtil.SaveSysOperateLog(insert, userPrincipal, "save", "1", this.getClass().getName());
		} catch (Exception e) {
			// TODO: handle exception
			LOGGER.error("saveAndLog func exception:"+e.toString());
		//	e.printStackTrace();
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("物料新增失败", "default_module"));
		}
		
	}

	/**
	 * 
	 * @Description: 物料信息逻辑删除及日志写入方法
	 * @author hqj
	 * @date 2022年8月18日 上午10:15:32
	 * @param userPrincipal
	 * @param ci
	 * @param fieldName
	 */
	public void deleteAndLog(UserPrincipal userPrincipal, BaseDomain ci,String fieldName) {
		try {
			// 数据逻辑删除
			DBUtil.logicalDelete(ci, fieldName);
			// 删除日志保存
			SysLogUtil.SaveSysOperateLog(ci, userPrincipal, "deleteAndLog", "3", this.getClass().getName());
		} catch (Exception e) {
			// TODO: handle exception
			LOGGER.error("deleteAndLog func exception:"+e.toString());
			LOGGER.error("deleteAndLog func cause:"+e.getCause().toString());
			//e.printStackTrace();
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("物料删除失败", "default_module"));
		}
	}
	
	/**
	 * 
	 * @MethodName: queryBomListByItem
	 * @Description: 根据item获取对应关联的bom列表
	 * @author wangxiang
	 * @param userPrincipal
	 * @return List<CoItemVo>
	 * @date 2022-08-26 05:15:38
	 */
	public List<CoBom> queryBomListByItem(String coItemId){
		
		List<CoBom> dataList =ServiceFacade.getDaoSupport().queryForBeanList("SELECT * FROM T_CO_BOM WHERE ITEM_CODE_ID=? ",new Object[] {coItemId}, CoBom.class);
		
		return dataList;
		
	}
	/**
	 * 
	 * @MethodName: queryBomListByItem
	 * @Description: 根据item获取对应关联的bom列表
	 * @author wangxiang
	 * @param userPrincipal
	 * @return List<CoItemVo>
	 * @date 2022-08-26 05:15:38
	 */
	public List<CoItem> queryItemInfo(String coItemId){
		
		List<CoItem> dataList =ServiceFacade.getDaoSupport().queryForBeanList("SELECT * FROM T_CO_ITEM WHERE ID=? ",new Object[] {coItemId}, CoItem.class);
		
		return dataList;
		
	}
	/**
	 * 
	 * @MethodName: queryBomById
	 * @Description: 获取产品BOM详情
	 * @author wangxiang
	 * @param id
	 * @return CoBomView
	 * @date 2022-11-28 15:45:31
	 */
	public CoBomVo queryBomById(String id) {
		
		CoBomVo bom = ServiceFacade.getDaoSupport().queryForBean(" SELECT * FROM T_CO_BOM WHERE ID = ?  ", new Object[] {id},CoBomVo.class);
		
		String sql = " SELECT T.* ,T1.ITEM_CODE,T1.ITEM_NAME,T1.ITEM_SPEC FROM T_CO_BOM_DETAIL T "
				+ " LEFT JOIN T_CO_ITEM T1 ON T.ITEM_CODE_ID = T1.ID "
				+ " WHERE T.BOM_ID = ? ";
		List<CoBomDetailVo> detailist = ServiceFacade.getDaoSupport().queryForBeanList(sql, new Object[] {id},CoBomDetailVo.class);
		if(detailist!=null) {
			//获取替代料
			for (CoBomDetailVo coBomDetail : detailist) {
				String dataAuth = bom.getDataAuth();
				String modelCodeId = bom.getId();
				String modelVer = bom.getModelVer();
				String itemCodeId = coBomDetail.getItemCodeId();
				String replaceSql = " SELECT * FROM T_CO_ITEM_REPLACE WHERE MODEL_CODE_ID = ?  AND MODEL_VER =? AND  MAIN_ITEM_ID = ? AND DATA_AUTH= ? AND BOM_DETAIL_ID = ?";
				List<CoItemReplace> coItemReplaceList = ServiceFacade.getDaoSupport().queryForBeanList(replaceSql,
						new Object[] { modelCodeId, modelVer, itemCodeId, dataAuth, coBomDetail.getId() },
						CoItemReplace.class);
				if(coItemReplaceList!=null && coItemReplaceList.size()> 0) {
					List<String> itemReplaceList = new ArrayList<String>();
					for (int i = 0; i < coItemReplaceList.size(); i++) {
						itemReplaceList.add(coItemReplaceList.get(i).getReplaceItemId());
					}
					coBomDetail.setItemReplace(itemReplaceList);
				}
			}
		}
		bom.setDetailList(detailist);
		return bom;
	}


	/**
	 * 
	 * @MethodName: queryBomByPk
	 * @Description: 根据主键获取产品BOM
	 * @author wangxiang
	 * @param pk
	 * @return CoBom
	 * @date 2022-11-29 17:49:08
	 */
	public CoBom queryBomByPk(String pk) {
		CoBom bom = ServiceFacade.getDaoSupport().queryForBean(" SELECT * FROM T_CO_BOM WHERE ID = ?  ", new Object[] {pk},CoBom.class);
		return bom;
	}
	

	/**
	 * 
	 * @MethodName: queryBomVerByItemCodeId
	 * @Description: 根据物料id 获取已经存在的物料版本 
	 * @author wangxiang
	 * @param itemCodeId
	 * @return List<CoBom>
	 * @date 2022-11-29 11:34:22
	 */
	public List<CoBom>  queryBomVerByItemCodeId(String itemCodeId) {
		
		String sql =" SELECT * FROM T_CO_BOM WHERE ITEM_CODE_ID = ? AND IS_VALID ='Y' ";
		
		return ServiceFacade.getDaoSupport().queryForBeanList(sql, new Object[] {itemCodeId}, CoBom.class);
	}



	/**
	 * 
	 * @MethodName: updateBomInfo
	 * @Description:更新产品BOM 
	 * @author wangxiang
	 * @param bom void
	 * @date 2022-11-29 17:54:58
	 */
	public void updateBomInfo(CoBom bom) {
		
		 ServiceFacade.getDaoSupport().update(bom,true);
		
	}



	/**
	 * 
	 * @MethodName: delBomDetailByBomId
	 * @Description:根据BomId,删除明细 
	 * @author wangxiang
	 * @param id void
	 * @date 2022-11-29 18:47:22
	 */
	public void delBomDetailByBomId(String id) {
		
		String sql = " delete from T_CO_BOM_detail where bom_id = ?  ";
		
		 ServiceFacade.getDaoSupport().executeSQL(sql ,new Object[] {id});
		
	}



	/**
	 * 
	 * @MethodName: insertBomDetail
	 * @Description:新增BOM物料明细 
	 * @author wangxiang
	 * @param detail void
	 * @date 2022-11-29 18:57:00
	 */
	public void insertBomDetail(CoBomDetailVo detail) {
		 ServiceFacade.getDaoSupport().insert(detail);
	}



	/**
	 * 
	 * @MethodName: insertBomInfo
	 * @Description: 新增产品bom
	 * @author wangxiang
	 * @param b void
	 * @date 2022-11-29 19:33:43
	 */
	public void insertBomInfo(CoBom b) {
		 ServiceFacade.getDaoSupport().insert(b);	
	}


	/**
	 * 
	 * @MethodName: insertItemRepalace
	 * @Description: 可代替料新增
	 * @author wangxiang
	 * @param repalace void
	 * @date 2022-11-29 20:13:06
	 */
	public void insertItemRepalace(CoItemReplace repalace) {
		 ServiceFacade.getDaoSupport().insert(repalace);	
	}





	/**
	 * 
	 * @MethodName: delItemRepalaceByModelCode
	 * @Description: 
	 * @author wangxiang
	 * @param bomId 产品bomId
	 * @param modelVer 版本号
	 * @date 2022-11-30 09:54:42
	 */
	public void delItemRepalaceByBomId(String bomId) {
		
		String delSql = " DELETE FROM T_CO_ITEM_REPLACE WHERE MODEL_CODE_ID = ?   ";
		
		ServiceFacade.getDaoSupport().executeSQL(delSql, new Object[] {bomId});
	}



	/**
	 * 
	 * @MethodName: isExistBomVer
	 * @Description: 判断当前料号是否存在相同版本
	 * @author wangxiang
	 * @param itemCodeId
	 * @param modelVer
	 * @return int
	 * @date 2022-11-30 10:02:03
	 */
	public int isExistBomVer(String itemCodeId, String modelVer,String dataAuth) {
		
		String sql = " SELECT COUNT(1) FROM T_CO_BOM WHERE ITEM_CODE_ID = ? AND MODEL_VER = ? AND DATA_AUTH = ?  ";
		
		return ServiceFacade.getDaoSupport().queryForInt(sql,new Object[] {itemCodeId,modelVer,dataAuth});
	}
	/**
	 * 判断当前组织机构产品料号是否存在
	 */
	public String getProductExist(String itemCodeId,String dataAuth) {
		String sql="SELECT T.ID\r\n" + 
				"FROM T_CO_ITEM  T \r\n" + 
				"LEFT  JOIN T_CO_ITEM_EXTEND T2 ON T2.ITEM_ID = T.ID AND T.DATA_AUTH = T2.DATA_AUTH\r\n" + 
				"LEFT JOIN SY_DEPT T3  ON T3.ID = T.DATA_AUTH\r\n" + 
				"LEFT JOIN SY_DICT_VAL T4 ON T4.DICT_CODE = 'ITEM_ATTR'   AND T4.CODE = T2.ITEM_ATTR\r\n" + 
				"LEFT JOIN SY_DICT_VAL T5 ON T5.DICT_CODE = 'ITEM_GENRE'   AND T5.CODE = T2.ITEM_GENRE\r\n" + 
				"WHERE T.ITEM_CODE=? and T.DATA_AUTH=?";
	return	ServiceFacade.getDaoSupport().queryForObject(sql, new Object[] {itemCodeId,dataAuth}, String.class);
		
	}
	//搜索生产阶别字典
    public static HashMap getStepDictCode() {
    	HashMap codeMap = new HashMap();
        String sql = " SELECT T.CODE,T.VALUE FROM SY_DICT_VAL T  WHERE T.DICT_CODE='PRODUCT_STEP'" ;
                
        List<Map<String, Object>> queryForMapList = ServiceFacade.getDaoSupport().queryForMapList(sql);
       if (queryForMapList!=null&&queryForMapList.size()>0) {
		 queryForMapList.forEach(code->{
			 codeMap.put(code.get("VALUE"),code.get("CODE"));
		 });
	} 
   return codeMap;
    }



	public int isExistBomVerById(String itemCodeId, String modelVer, String dataAuth, String id) {
		// TODO Auto-generated method stub
		IWrapper<CoBom> wrapper = WrapperBuilder.create(CoBom.class);
		wrapper.eq(CoBom::getItemCodeId, itemCodeId)
		.eq(CoBom::getModelVer, modelVer)
		.eq(CoBom::getDataAuth, dataAuth)
		.neq(CoBom::getId, id);
		 int count =(int) ServiceFacade.getDaoSupport().count(wrapper);
	    return count;
	}
}

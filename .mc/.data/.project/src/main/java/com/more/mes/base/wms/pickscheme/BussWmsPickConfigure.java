package com.more.mes.base.wms.pickscheme;

import java.util.List;

import com.more.buss.db.wms.wmspickconfigure.WmsPickConfigure;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.wms.pickscheme.vo.PickSchemeMemoVo;
import com.more.mes.base.wms.pickscheme.vo.PickSchemeTableVo;


/**  
 * @ClassName: BussWmsPickConfigure
 * @Description: TODO
 * @author chs
 * @date 2022-09-21 03:51:24 
*/

public class BussWmsPickConfigure {
	
	/**  
	* @Title: isExistCode  
	* @Description: 插入时校验同种管控类型和管控值，只能关联一种拣货方案  
	* @param @param pickType
	* @param @param pickValue
	* @param @param dataAuth    参数  
	* @return void    返回类型  
	* @throws  
	*/  
	public static void isExistCode(String pickType,String pickValue, String dataAuth) {
		// TODO Auto-generated method stub
		String sql = "SELECT COUNT(1) FROM T_WMS_PICK_CONFIGURE T WHERE T.PICK_TYPE = ? AND T.PICK_VALUE = ? AND T.DATA_AUTH = ?";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		int count = daoSupport.queryForInt(sql, pickType,pickValue, dataAuth);
		if(count > 0 ) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("同种管控类型和管控值，只能关联一种拣货方案", "default_module"));
		}
	}
	
	/**
	 * 
	 * @Description:根据方案id获得备注
	 * @author chs
	 * @date 2022年9月23日 下午5:57:09
	 * @param schemeId
	 * @param dataAuth
	 * @return
	 */
	public static PickSchemeMemoVo getMemo(String schemeId, String dataAuth) {
		String selectSql = "SELECT T.ID  AS SCHEME_ID,T.MEMO AS MEMO  FROM   T_WMS_PICK_SCHEME T  WHERE T.ID=?  AND T.DATA_AUTH =?";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		PickSchemeMemoVo pickSchemeVo =  daoSupport.queryForBean(selectSql, new Object[] { schemeId, dataAuth }, PickSchemeMemoVo.class);
		return pickSchemeVo;
	}
	
	/**
	 * 
	 * @Description:根据方案id获得拣货策略表格数据
	 * @author chs
	 * @date 2022年9月23日 下午5:57:09
	 * @param schemeId
	 * @param dataAuth
	 * @return
	 */
	public static List<PickSchemeTableVo> getTable(String schemeId, String dataAuth) {
		String selectSql = "SELECT T.ORDER_BY AS ORDER_BY,T.TACTICS_NAME AS TACTICS_NAME,T.FIFO_DAY AS FIFO_DAY,T.TACTICS_DESC AS TACTICS_DESC FROM  T_WMS_PICK_SCHEME_DETAIL T  WHERE T.SCHEME_ID=?  AND t.DATA_AUTH =?";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		List<PickSchemeTableVo> pickSchemeVo =  (List<PickSchemeTableVo>) daoSupport.queryForBeanList(selectSql, new Object[] { schemeId, dataAuth }, PickSchemeTableVo.class);
		return pickSchemeVo;
	}
	


	/**  
	* @Title: editIsExistCode  
	* @Description: 修改时校验同种管控类型和管控值，只能关联一种拣货方案  
	* @param @param id
	* @param @param pickType
	* @param @param pickVal
	* @param @param dataAuth    参数  
	* @return void    返回类型  
	* @throws  
	*/  
	public static void editIsExistCode(String id, String pickType, String pickVal, String dataAuth) {
		// TODO Auto-generated method stub
		String selectSql = "SELECT count(1)\r\n" + "  FROM T_WMS_PICK_CONFIGURE T\r\n"
				+ " WHERE T.ID != ? AND T.PICK_TYPE = ?\r\n" + "   AND T.PICK_VALUE = ?\r\n"
				+ "   AND T.DATA_AUTH = ? \r\n";
		DaoSupport daoSupport =  ServiceFacade.getDaoSupport();
		int count = daoSupport.queryForInt(selectSql,id,pickType,pickVal,dataAuth);
		if(count > 0 ) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("同种管控类型和管控值，只能关联一种拣货方案", "default_module"));
		}
	}


	/**@Description: TODO 查询拣货策略信息
	 * @param id
	 * @return
	 * @return int
	 * @version v1.0
	 * @author lgh
	 * @date 2022年11月14日
	 */
	public int getPickTacticsById(String id) {
		String sql="SELECT COUNT(*) FROM T_WMS_PICK_CONFIGURE WHERE SCHEME_ID= ? ";
		int count=ServiceFacade.getDaoSupport().queryForInt(sql, id);
		return count;
	}

}

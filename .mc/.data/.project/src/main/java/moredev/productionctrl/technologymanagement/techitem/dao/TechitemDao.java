package moredev.productionctrl.technologymanagement.techitem.dao;

import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.sdk.ServiceFacade;
/**
 * 
 * @author 作者 : cgc
 * @version 创建时间：2023年1月5日 上午9:28:35
 * @description 关键物料管控公共类
 */
public class TechitemDao {
	/**
	 * 
	 * @Title: isExistTechitemAdd 
	 * @author cgc
	 * @date 2023年1月5日上午9:27:59
	 * @Description:新增关键物料管控的唯一校验
	 * @Param: modelCode 产品料号 modelVer 版本号 productStep 生产阶别 groupCode 生产工序code
	 *         productSide 生产面别 dataAuth 组织机构
	 */
	public static void isExistTechitemAdd(String modelCodeId, String modelVer, String productStep,
			String productSide, String groupId, String dataAuth) {
		// TODO Auto-generated method stub
		String sql = "SELECT count(1)\r\n" + "  FROM T_CO_TECH_ITEM T\r\n" + " WHERE T.MODEL_CODE_ID = ?\r\n"
				+ "   AND T.MODEL_VER = ?\r\n" + "   AND T.PRODUCT_STEP = ?\r\n" + "   AND T.PRODUCT_SIDE = ?\r\n"
				+ "   AND T.GROUP_ID = ?\r\n" + "   AND T.DATA_AUTH = ? ";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		int count = daoSupport.queryForInt(sql , modelCodeId, modelVer, productStep, productSide, groupId, dataAuth );
		if (count > 0) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("注：该产品料号+版本号+生产阶别+生产面别+工序存在唯一性重复", "default_module"));
		}
	}
	
	/**
	 * 
	 * @Title: isExistModelCodeId 
	 * @author cgc
	 * @date 2023年1月5日下午1:53:11
	 * @Description:新增产品料号的唯一校验
	 */
	public static Boolean isExistModelCodeId(String modelCodeId,String dataAuth) {
		// TODO Auto-generated method stub
		String sql = "SELECT count(1) FROM T_CO_TECH_ITEM T WHERE T.MODEL_CODE_ID = ? AND T.DATA_AUTH=? AND T.IS_DEFAULT='Y'";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		int count = daoSupport.queryForInt(sql , modelCodeId, dataAuth );
		if (count > 0) {
			return false;
		}else {
			return true;
		}
	}
	
	/**
	 * 
	 * @Title: isExistModelCodeIdEdit 
	 * @author cgc
	 * @date 2023年1月5日下午1:53:11
	 * @Description:修改产品料号的唯一校验
	 */
	public static Boolean isExistModelCodeIdEdit(String modelCodeId,String dataAuth, String id) {
		// TODO Auto-generated method stub
		String sql = "SELECT count(1) FROM T_CO_TECH_ITEM T WHERE T.MODEL_CODE_ID = ? AND T.DATA_AUTH=? AND T.IS_DEFAULT='Y' AND T.ID != ?";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		int count = daoSupport.queryForInt(sql , modelCodeId, dataAuth , id );
		if (count > 0) {
			return false;
		}else {
			return true;
		}
	}
	
	/**
	 * 
	 * @Title: updateDefaultModelCodeId 
	 * @author cgc
	 * @date 2023年1月5日下午1:55:17
	 * @Description:当该产品料号已有默认配置时,确认操作后更改默认标识
	 */
	public static void updateDefaultModelCodeId(String modelCodeId,String dataAuth) {
		// TODO Auto-generated method stub
		String sql = "update T_CO_TECH_ITEM set IS_DEFAULT='N' WHERE MODEL_CODE_ID = ? AND DATA_AUTH=? AND IS_DEFAULT='Y'";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        daoSupport.executeSQL(sql , modelCodeId, dataAuth );
	}
}

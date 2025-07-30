package com.more.mes.base.qm.testfile;

import java.util.List;
import java.util.Map;

import org.apache.axis2.dataretrieval.ServiceData;

import com.more.buss.db.testfile.QmFile;
import com.more.buss.db.testfile.QmFileItem;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.qm.testfile.model.vo.TestFile;

/**  
* @ClassName: BussTestFile  
* @Description: 检验文档共用类(这里用一句话描述这个类的作用)  
* @author chs
* @date 2022年10月8日  
*    
*/  
public class BussTestFile {

	/**  
	* @Title: isExitFileNo  
	* @Description: 文档编号唯一性校验  
	* @param @param fileNo
	* @param @param dataAuth
	* @param @return    参数  
	* @return int    返回类型  
	* @throws  
	*/  
	public static void isExitFileNo(String fileNo, String dataAuth) {
		// TODO Auto-generated method stub
		String sql = " select count(1) from T_QM_FILE WHERE FILE_NO=? and DATA_AUTH=? ";
		DaoSupport daoSupport =  ServiceFacade.getDaoSupport();
		int count = daoSupport.queryForInt(sql,fileNo,dataAuth);
		if(count > 0 ) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("该文档编号已存在", "default_module"));
		}
	}

	/**  
	* @Title: getTestFileInfo  
	* @Description:  新增检验文档信息是否重复（每个检验阶别检验类型仅能有一个为默认的）  
	* @param @param testStep
	* @param @param sampleType
	* @param @param dataAuth
	* @param @param isDefault
	* @param @return    参数  
	* @return Map    返回类型  
	* @throws  
	*/  
	public static void getTestFileInfo(String testStep, String sampleType, String dataAuth, String isDefault) {
		// TODO Auto-generated method stub
		String sql = "  select id from T_QM_FILE where TEST_STEP=?  and  DATA_AUTH =? and IS_DEFAULT =?";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		Map testFileItemInfo = daoSupport.queryForMap(sql, new Object[] { testStep, dataAuth, isDefault });
		if (null != testFileItemInfo && testFileItemInfo.size() > 0) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("每个检验阶别仅能有一个为默认的", "default_module"));
		}
	}

	/**  
	* @Description: 新增检验文档信息是否重复（每个物料或产品相同检验阶别和检验类型只能关联一份检验文档） 
	* @param @param testStep
	* @param @param sampleType
	* @param @param dataAuth
	* @param @param substring
	* @param @return    参数  
	* @return Map    返回类型  
	* @author chs
	* @date 2022年10月13日 
	*/  
	public static void getTestFileItemInfo(String testStep, String sampleType, String dataAuth, String itemCodeId) {
		// TODO Auto-generated method stub
		String sql = "  select count(1) from T_QM_FILE T LEFT JOIN T_QM_FILE_ITEM T1 on T.ID = T1.FILE_ID"
				+ "   where T.TEST_STEP=?  and  T.DATA_AUTH =? AND T1.ITEM_CODE_ID in( " + itemCodeId + " )";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		int  count = daoSupport.queryForInt(sql, new Object[] { testStep, dataAuth });
		if (count > 0) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("每个物料或产品相同检验阶别和检验类型只能关联一份检验文档", "default_module"));
		}
	}

	/**  
	* @Description: 修改检验文档信息是否重复（每个检验阶别检验类型仅能有一个为默认的）   
	* @param @param testStep
	* @param @param sampleType
	* @param @param dataAuth
	* @param @param isDefault
	* @param @param id    参数  
	* @return void    返回类型  
	* @author chs
	* @date 2022年10月14日 
	*/  
	public static void getEditTestFileInfo(String testStep, String sampleType, String dataAuth, String isDefault,
			String id) {
		// TODO Auto-generated method stub
		String sql = "  select count(1) from T_QM_FILE where TEST_STEP=?  and  DATA_AUTH =? and IS_DEFAULT =? and id != ?";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		int  count = daoSupport.queryForInt(sql, new Object[] { testStep, dataAuth, isDefault, id });
		if (count > 0) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("每个检验阶别检验类型仅能有一个为默认的", "default_module"));
		}
	}

	/**  
	* @Description: 修改检验文档信息是否重复（每个物料或产品相同检验阶别和检验类型只能关联一份检验文档） 
	* @param @param testStep
	* @param @param sampleType
	* @param @param dataAuth
	* @param @param substring
	* @param @param id    参数  
	* @return void    返回类型  
	* @author chs
	* @date 2022年10月14日 
	*/  
	public static void getEditTestFileItemInfo(String testStep, String sampleType, String dataAuth, String itemCodeIds,
			String id) {
		// TODO Auto-generated method stub
		String sql = "  select count(1) from T_QM_FILE T LEFT JOIN T_QM_FILE_ITEM T1 on T.ID = T1.FILE_ID"
				+ "   where T.TEST_STEP=?  and  T.DATA_AUTH =? AND T1.ITEM_CODE_ID in (" + itemCodeIds
				+ ") and t.id not in (?)";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		int  count = daoSupport.queryForInt(sql, new Object[] { testStep, dataAuth, id });
		if (count > 0) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("每个物料或产品相同检验阶别只能关联一份检验文档", "default_module"));
		}
	}

	
	/**
	 * @Description: 获取检验文档文件
	 * @Param: testStep 检验阶别
	 * @Param: itemCode 物料料号
	 * @Param: dataAuth 组织机构
	 * @Author: wzy
	 * @ChangeLog: 2020-8-31 wzy 创建方法 getTestFileInfo
	 */
	public static Map<String, Object> getTestFileInfo(String itemCodeId, String testStep, String dataAuth) {
		String sql = " SELECT t.FILE_NAME,t.FILE_PATH,t.FILE_DISPLAY_NAME FROM T_QM_FILE T "
				+ " LEFT JOIN T_QM_FILE_ITEM T1  ON T1.FILE_ID = T.ID   WHERE T1.ITEM_CODE_ID=? "
				+ " AND T.TEST_STEP = ?   AND T.DATA_AUTH = ? ";
		Map<String, Object> map = ServiceFacade.getDaoSupport().queryForMap(sql, new Object[] { itemCodeId, testStep, dataAuth });

		if (map != null && !map.isEmpty()) {
			return map;
		} else {
			sql = " SELECT t.FILE_NAME,t.FILE_PATH,t.FILE_DISPLAY_NAME FROM T_QM_FILE T " + " WHERE T.TEST_STEP = ? "
					+ " AND T.DATA_AUTH = ? " + " AND IS_DEFAULT='Y' ";
			map = ServiceFacade.getDaoSupport().queryForMap(sql, new Object[] { testStep, dataAuth });
		}
		return map;
	}

	/**
	 * 
	 * @MethodName: getFileInfoList
	 * @Description: 根据附件id获取文件信息
	 * @author wangxiang
	 * @param uploadfiel  文件id或者groupId
	 * @return List<TestFile>
	 * @date 2023-06-28 15:06:36
	 */
	public static List<TestFile> getFileInfoList(String uploadfiel) {
		
		String sql = " SELECT ID AS FILE_ID,SHOW_NAME AS FILE_NAME,PATH AS FILE_PATH  FROM MS_UPLOAD_FILE WHERE GROUP_ID = ? OR ID = ? ";
		
		return	ServiceFacade.getDaoSupport().queryForBeanList(sql,new Object[] {uploadfiel,uploadfiel}, TestFile.class);
	}

	
}

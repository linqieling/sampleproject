
package moredev.pdainfo.qcmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.i18n.MessageSource;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.common.cls.commonmode.CommonMethod;
import moredev.common.cls.commonmode.DataBaseUtils;
import moredev.qmsinfo.qualityrestriction.dao.BussFAIInspection;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.http.IHttpService;

/**
 *
  * 获取首检检验项目(需要输入SN后才有数据)
 * @author 李长斌
 * 2024-10-30
 */
public class InitCheckInsItemListImpl implements IHttpService<Object> {
	
	private static Logger logging = LoggerFactory.getLogger(InitCheckInsItemListImpl.class);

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
		// 检验单号
		String docNo = context.getRequest().getParameter("docNo");
		// itemSn
		String itemSn = context.getRequest().getParameter("itemSn");
		// 检验号ID
		String docId = context.getRequest().getParameter("docId");
		// itemCodeId
		String itemCodeId = context.getRequest().getParameter("itemCodeId");
		// schemeId
		String schemeId = context.getRequest().getParameter("schemeId");
		// 抽检工序Id
		String qcGroupId = context.getRequest().getParameter("qcGroupId");
				
		if (StrKit.isEmpty(name)) {
			return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("用户名不能为空", "pda_info"));
		}

		if (StrKit.isEmpty(languageType)) {
			languageType = "zh_CN";
		}

		if (StrKit.isEmpty(dataAuth)) {
			return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("组织机构不能为空", "pda_info"));
		}
		MessageSource messageSource = ServiceFacade.getMessageSource();
		HashMap<String, Object> map = new HashMap<String, Object>(16);
		DataBaseUtils utils = new DataBaseUtils();
		//获取首件检验状态列表
		List<Map<String, Object>> statusList = utils.getDictList("FAI_STATUS_TYPE");
		map.put("statusList", statusList);
		
		//获取班别列表
		List<Map<String, Object>> groupList = utils.getDictList("CALW_GROUP", dataAuth);
		map.put("groupList", groupList);
		
		//1，先查出检验号，SN对应的抽检产品信息
		 List<Map<String, Object>> proList = getProductInfo(docId,itemSn);
		 if (proList == null || proList.size()==0) {
			return Result.fail(messageSource.getProText("产品信息获取失败", "default_module"));
		}
		String moNumber=""; 
		for (int i = 0; i < proList.size(); i++) {
			Object moNumberObject=proList.get(0).get("MO_NUMBER");
			if (moNumberObject!=null) {
				moNumber = moNumberObject.toString();
			}
		} 
		
		//
		
        List<Map<String, Object>> itemList = new ArrayList<Map<String, Object>>();
       
        try {
            // 该产品sn是否存在检验单中
            // snExist=BussFAIInspection.checkFAIOutSn(dataId, proSn);
            int snExist = checkTestProSnDetailInfo(moNumber, itemSn, dataAuth);
            if (snExist == 0) {
                return Result.fail(messageSource.getProText("制令单中不存在该产品SN", "default_module"));
            }

            //好像没有需要detailFlag
//            if (null == detailFlag) {
                // 该产品sn是否存在其他未审核的检验单中
                snExist = BussFAIInspection.checkTestFAIProSn(docId, itemSn, dataAuth);
                if (snExist > 0) {
                    return Result.fail(messageSource.getProText("该产品SN已存在其他未审核的检验单中", "default_module"));
                }

                // 该产品sn是否是未维修
                snExist = BussFAIInspection.checkTestFAINgProSn(docId, itemSn, dataAuth);
                if (snExist > 0) {
                    return Result.fail(messageSource.getProText("该产品SN未维修", "default_module"));
                }

                // 该检验单为系统生成，校验输入的产品sn是否存在该检验单中
                snExist = BussFAIInspection.checkTestFAISourceProSn(docId, itemSn, dataAuth);
                if (snExist == 0) {
                    return Result.fail(messageSource.getProText("检验单为系统生成，产品SN不存在该检验单中", "default_module"));
                }

                // 该产品sn的当前工序是否与抽检工序一致
                snExist = BussFAIInspection.checkTestFAIQcGroupProSn(docId, itemSn, dataAuth);
                if (snExist == 0) {
                    return Result.fail(messageSource.getProText("产品sn的当前工序与抽检工序不一致", "default_module"));
                }
//            }

            // 该产品sn是否存在检验项目

            int count = BussFAIInspection.checkFAITestItem(docId, itemSn);
            if (count ==0) {
                // 工序+料号
            	itemList = getFAIDefaultTestItemInfo(qcGroupId, dataAuth, itemCodeId);

                if (null == itemList || itemList.isEmpty()) {
                    // 机型+料号
                    itemList = getFAIDefaultTestModelInfo(qcGroupId, dataAuth, itemCodeId);
                    if (null == itemList || itemList.isEmpty()) {
                    	itemList = getFAIDefaultTestItemIdInfo(dataAuth, itemCodeId);
                    	if (null == itemList || itemList.isEmpty()) {
                    		// 检验项目界面的默认
                            itemList = getFAIDefaultTestItem(dataAuth);
                            if (null == itemList || itemList.isEmpty()) {
                                return Result.fail(messageSource.getProText("首检未配置默认的检验项目", "default_module"));
                            }
						}
                    }
                }
                
                for (int i = 0; i < itemList.size(); i++) {
                	Map<String, Object> itemMap = itemList.get(i);
                	//前端需要唯一ID 所以需要生成
        			String id = IdKit.simpleUUID();
        			itemMap.put("ID", id);
				}
                
                //count ==0 应该是没图片的 所以不需要下列方法
//                for (int i = 0; i < itemList.size(); i++) {
//                	Map<String, Object> itemMap = itemList.get(i);
////                	//文件
////                	String fileId = (String)itemMap.get("TEST_FILE");
////					List<com.more.fw.api.file.model.UploadFile> fileList = ServiceFacade.getFileService().getUploadFilesByGroupId(fileId);
////					itemMap.replace("TEST_FILE", fileList);
//					//图片
//                	String imgId = (String)itemMap.get("IMAGE_LIST");
//					List<com.more.fw.api.file.model.UploadFile> imgList = ServiceFacade.getFileService().getUploadFilesByGroupId(imgId);
//					itemMap.replace("IMAGE_LIST", imgList);
//				}
            } else {
                itemList = getFAIProSnTestItemInfo(docId, itemSn);
                for (int i = 0; i < itemList.size(); i++) {
                	Map<String, Object> itemMap = itemList.get(i);
                	//前端需要唯一ID 所以需要生成
        			String id = IdKit.simpleUUID();
        			itemMap.put("ID", id);
                	
//                	//文件
//                	String fileId = (String)itemMap.get("TEST_FILE");
//					List<com.more.fw.api.file.model.UploadFile> fileList = ServiceFacade.getFileService().getUploadFilesByGroupId(fileId);
//					itemMap.replace("TEST_FILE", fileList);
					//图片
                	String imgId = (String)itemMap.get("TEST_IMAGE");
					List<com.more.fw.api.file.model.UploadFile> imgList = ServiceFacade.getFileService().getUploadFilesByGroupId(imgId);
					ArrayList<String> imgTempList=new ArrayList<String>();
					for (int j = 0; j < imgList.size(); j++) {
						Object pathObject = imgList.get(j).getPath();//.get("PATH");
						if (pathObject!=null) {
							//原始图片路径 有问题
							String path=pathObject.toString();
							if (StrKit.isNotEmpty(path)) {
								//需要转换为浏览器可以直接访问到的URL
								String realPath = ServiceFacade.getStorageService().getOpenFileUrl(path);
								imgTempList.add(realPath);
								System.out.println("realPath="+realPath);
//								itemMap.replace("IMAGE_LIST", imgTempList);
							}
						}
					}
					itemMap.replace("IMAGE_LIST", imgTempList);
				}
            }
            ServiceFacade.getDaoSupport().convertMapKey(itemList, MapKeyCaseType.UPPER);
            map.put("contents", itemList);
            return Result.success(messageSource.getProText("获取成功", "default_module"), map);
        } catch (Exception e) {
        	logging.error("执行异常："+ this.getClass(),e);
            return Result.fail(messageSource.getProText("执行异常", "default_module"), e.getMessage());
        }
        

//		List<Map<String, Object>> list = getMidItemInfo(docNo,itemSn, dataAuth);
//		
//		if (list!=null && list.size()>0) {
//			for (int i = 0; i < list.size(); i++) {
//				Map<String, Object> itemMap=list.get(i);
//				Object object = list.get(i).get("ERROR_CODE");
//				if (object!=null) {
//					String errorCode=object.toString();
//					if (StrKit.isNotEmpty(errorCode)) {
//						List<Map<String, Object>> errorList=utils.getErrorCodeNameList(errorCode, dataAuth);
//						if (errorList!=null && errorList.size()>0) {
//							//不良代码名称Object
//							Object errorNameObject = list.get(i).get("ERROR_NAME");
//							if (errorNameObject!=null) {
//								//不良代码名称
//								String errorCodeName=errorNameObject.toString();
//								if (StrKit.isNotEmpty(errorCodeName)) {
//									itemMap.put("ERROR_CODE_NAME", errorCodeName);
//								}
//							}
//						}
//					}
//				}
//				ArrayList<String> imgList=new ArrayList<String>();
//				Object imageObject = list.get(i).get("TEST_IMAGE");
//				if (imageObject!=null) {
//					//图片ID
//					String imageId=imageObject.toString();
//					if (StrKit.isNotEmpty(imageId)) {
//						
//						List<Map<String, Object>> imageInfoList=getImageInfo(imageId);
//						//一个id对应多条数据,一个图片一行数据
//						if (imageInfoList!=null && imageInfoList.size()>0) {
//							for (int j = 0; j < imageInfoList.size(); j++) {
//								Object pathObject = imageInfoList.get(j).get("PATH");
//								if (pathObject!=null) {
//									//原始图片路径 有问题
//									String path=pathObject.toString();
//									if (StrKit.isNotEmpty(path)) {
//										//需要转换为浏览器可以直接访问到的URL
//										String realPath = ServiceFacade.getStorageService().getOpenFileUrl(path);
//										imgList.add(realPath);
//										System.out.println("realPath="+realPath);
////										itemMap.put("IMAGE_LIST", imgList);
//									}
//								}
//							}
////							Object pathObject = imageInfoList.get(0).get("PATH");
////							if (pathObject!=null) {
////								//原始图片路径 有问题
////								String path=pathObject.toString();
////								if (StrKit.isNotEmpty(path)) {
////									//需要转换为浏览器可以直接访问到的URL
////									String realPath = ServiceFacade.getStorageService().getOpenFileUrl(path);
////									System.out.println("realPath="+realPath);
////									itemMap.put("IMAGE_LIST", realPath);
////								}
////							}
//						}
//						itemMap.put("IMAGE_LIST", imgList);
//					}
//				}
//			}
//		}
//		
//		for (int i = 0; i < list.size(); i++) {
//			//前端需要唯一ID 所以需要生成
//			String id = IdKit.simpleUUID();
//			Map<String, Object> itemMap = list.get(i);
//			itemMap.put("ID", id);
//		}
//		
//		map.put("contents", list);
//		CommonMethod.addLogForPost(url, ip, port, requestInfo,
//				new Gson().toJson(Result.success(map)), request);
//		return Result.success(map);
//	}
//	
//	/**
//	  * 获取图片信息
//	 * @param imageId
//	 * @return
//	 */
//	private List<Map<String, Object>> getImageInfo(String imageId) {
//		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
//		Map<String, String> params = new HashMap<String, String>(16);
//		StringBuffer sqlStr = new StringBuffer();
//		
//		sqlStr.append(
//				" SELECT T.* FROM MS_UPLOAD_FILE T\n" + 
//				"WHERE T.GROUP_ID=:GROUP_ID\n" );
//		params.put("GROUP_ID", imageId);
//		List<Map<String, Object>> list = null;
//		list = daoSupport.queryForMapList(sqlStr.toString(), params);
//		list = daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
//		return list;
//	}
//
//	/**
//	  * 获取检验项目类型信息
//	 * 
//	 * @param docNo    检验单号
//	 * @param dataAuth itemSn
//	 * @param dataAuth 组织机构
//	 */
//	public List<Map<String, Object>> getMidItemInfo(String docNo,String itemSn,String dataAuth) {
//		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
//		Map<String, String> params = new HashMap<String, String>(16);
//		StringBuffer sqlStr = new StringBuffer();
//		
//		sqlStr.append(
//				" SELECT T.ID,T.DATA_AUTH, \n" + 
//				"T.TEST_ITEM_TYPE,--项目类型\n" +  
//				"T2.VALUE AS ITEM_TYPE_NAME,--项目类型名称\n" + 
//				"T.TEST_ITEM_NAME,--项目名称\n" + 
//				"T.TEST_DEVICE,--设备\n" + 
//				"T.TEST_RANGE,--值域\n" + 
//				"T3.VALUE AS RANGE_NAME,--值域名称\n" + 
//				"T.MAX_VALUE,--上限值-固定值\n" + 
//				"T.MIN_VALUE,--下限值\n" + 
//				"T.TEST_VALUE,--测试值\n" + 
//				"T.TEST_RESULT,--检验结果\n" + 
//				"T4.VALUE AS TEST_RESULT_NAME,--检验结果名称\n" + 
//				"--良品数,暂未找到此字段\n" + 
//				"T.ERROR_QTY,--不良数\n" + 
//				"T.ERROR_CODE,--不良代码\n" + 
//				" '' AS ERROR_CODE_NAME,--不良代码名称,新接口根据ERROR_CODE获取再放进来\n" + 
//				"T.MEMO,--备注\n" + 
//				"T.TEST_IMAGE,--图片,是个ID(966ca47488d94092917d99480b105c78) 需要重新找出来\n" + 
//				"'' AS IMAGE_LIST\n" + 
//				"FROM T_QM_FAI_SN_ITEM T \n" + 
//				"LEFT JOIN T_QM_FAI_DOC_INFO T1 ON T1.ID=T.DOC_ID\n" + 
//				"LEFT JOIN SY_DICT_VAL T2 ON  T2.DICT_CODE='TEST_ITEM_TYPE' AND T.TEST_ITEM_TYPE = T2.CODE\n" + 
//				"LEFT JOIN SY_DICT_VAL T3 ON  T3.DICT_CODE='TEST_RANGE' AND T.TEST_RANGE = T3.CODE\n" + 
//				"LEFT JOIN SY_DICT_VAL T4 ON  T4.DICT_CODE='TEST_RESULT' AND T.TEST_RESULT = T4.CODE\n" + 
//				" WHERE\n" + 
//				"	T1.DOC_NO = :DOC_NO \n" + 
//				"	AND T.PRO_SN = :PRO_SN \n" + 
//				"	AND T.DATA_AUTH = :DATA_AUTH ");
//		params.put("DATA_AUTH", dataAuth);
//		params.put("DOC_NO", docNo);
//		params.put("PRO_SN", itemSn);
//		List<Map<String, Object>> list = null;
//		list = daoSupport.queryForMapList(sqlStr.toString(), params);
//		list = daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
//		return list;
	}

	 /**
     * @Description: 是否存在产品sn信息
     */
	private int checkTestProSnDetailInfo(String moNumber, String itemSn, String dataAuth) {
		  String sql = "SELECT count(1) FROM T_WIP_TRACKING T LEFT JOIN T_PM_MO_BASE T1 ON T1.MO_NUMBER = T.MO_NUMBER " +
	                " AND T1.DATA_AUTH = T.DATA_AUTH  WHERE 1 = 1  AND T1.MO_NUMBER =? AND T.PRO_SN=? AND T1.DATA_AUTH = ?";
	        int count = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[]{moNumber, itemSn, dataAuth});
	        return count;
	}

	/**
	 * 检验号，SN对应的抽检产品信息
	 * @param docId
	 * @param itemSn
	 * @return
	 */
	private List<Map<String, Object>> getProductInfo(String docId, String itemSn) {
		 String sql = "SELECT " +
	                " T.ID, " +
	                " T.PRO_SN AS PRODUCT_SN, " +
	                " T.PROJECT_NO, " +
	                " T2.PROJECT_NO AS PROJECT_NUMBER, " +
	                " T.QC_TIME, " +
	                " T.TEST_TIME, " +
	                " T.TEST_RESULT, " +
	                " T.MO_NUMBER " +
	                "FROM " +
	                " T_QM_FAI_SN_INFO T " +
	                " LEFT JOIN T_PM_PROJECT_BASE T2 ON T2.ID = T.PROJECT_NO " +
	                "WHERE " +
	                " T.DOC_ID = ? AND T.PRO_SN=?";
	        List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{docId,itemSn});
	        list = ServiceFacade.getDaoSupport().convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}
	
	 /**
     * @Description: 获取FAI默认项目（工序+产品料号）
     */
    public static List<Map<String, Object>> getFAIDefaultTestItemInfo(String groupCodeId, String dataAuth, String itemCodeId) {
        String sql = "select \r\n" +
                "       T2.TEST_ITEM_TYPE,\r\n" +
                "       T4.VALUE          AS TEST_ITEM_TYPE_NAME,\r\n" +
                "       T1.TEST_ITEM_SN,\r\n" +
                "       T2.TEST_ITEM_NAME,\r\n" +
                "       T1.TEST_RANGE,\r\n" +
                "       T5.VALUE          AS TEST_RANGE_NAME,\r\n" +
                "       T1.TEST_UNIT,\r\n" +
                "       T6.VALUE          AS TEST_UNIT_NAME,\r\n" +
                "       T1.MAX_VALUE,\r\n" +
                "       T1.MIN_VALUE,\r\n" +
                "       COALESCE(T2.UPLOADFILE_FLAG, 'N') UPLOADFILE_FLAG, \r\n" + 
                "	'' AS TEST_VALUE,	--测试值\n" + 
                "	'' AS TEST_RESULT,--检验结果 \n" + 
                "	'' AS TEST_RESULT_NAME,--检验结果名称 \n" + 
                "	'' AS ERROR_CODE,--不良代码 \n" + 
                "	'' AS ERROR_CODE_NAME,--不良代码名称,新接口根据ERROR_CODE获取再放进来 \n" + 
                "	'' AS MEMO,--备注 \n" + 
                "	'' AS TEST_IMAGE,--图片,是个ID(966ca47488d94092917d99480b105c78) 需要重新找出来 \n" + 
                "	'' AS IMAGE_LIST   \r\n" +
                "  from T_QM_TEST_ITEM_SETTING_SUB T1\r\n" +
                "  LEFT JOIN T_QM_TEST_ITEM T2\r\n" +
                "    ON T1.TEST_ITEM_SN = T2.TEST_ITEM_SN\r\n" +
                "   AND T1.DATA_AUTH = T2.DATA_AUTH\r\n" +
                "  LEFT JOIN T_QM_TEST_ITEM_SETTING t3\r\n" +
                "    on t1.ITEM_SETTING_ID = t3.id\r\n" +
                "  LEFT JOIN SY_DICT_VAL T4\r\n" +
                "    ON T4.DICT_CODE = 'TEST_ITEM_TYPE'\r\n" +
                "   AND T4.CODE = T2.TEST_ITEM_TYPE\r\n" +
                "  LEFT JOIN SY_DICT_VAL T5\r\n" +
                "    ON T5.DICT_CODE = 'TEST_RANGE'\r\n" +
                "   AND T5.CODE = T1.TEST_RANGE\r\n" +
                "  LEFT JOIN SY_DICT_VAL T6\r\n" +
                "    ON T6.DICT_CODE = 'TEST_UNIT'\r\n" +
                "   AND T6.CODE = T1.TEST_UNIT \r\n" +
                "  LEFT JOIN T_CO_GROUP T7\r\n" +
                "    ON T7.GROUP_CODE = T3.GROUP_CODE\r\n" +
                "   AND T7.DATA_AUTH = T3.DATA_AUTH\r\n" +
                " WHERE T3.TEST_STEP = '4'\r\n" +
                "   AND T3.DATA_AUTH = ? \r\n" +
                " AND T7.ID = ? \r\n" +
                "   AND T3.ITEM_CODE_ID = ? ";
        return ServiceFacade.getDaoSupport().queryForMapList(sql, new
                Object[]{dataAuth, groupCodeId, itemCodeId});
    }
    
    /**
     * @Description: 获取FAI默认项目（机型+产品料号）
     */
    public  List<Map<String, Object>> getFAIDefaultTestModelInfo(String groupCode, String dataAuth, String itemCodeId) {
        List<Map<String, Object>> proList = new ArrayList<Map<String, Object>>();
        Map<String, Object> proMap = new HashMap<String, Object>();

        String sql = " SELECT T.*\r\n" +
                "  FROM T_CO_ITEM T\r\n" +
                " WHERE 1 = 1\r\n" +
                "   AND T.ID = ?  AND T.DATA_AUTH = ?";
        proMap = ServiceFacade.getDaoSupport().queryForMap(sql, new Object[]{itemCodeId, dataAuth});
        String itemModel = proMap.get("ITEM_MODEL") != null ? proMap.get("ITEM_MODEL").toString() : "";
        if (!itemModel.equals("")) {
            sql = "select \r\n" +
                    "       T2.TEST_ITEM_TYPE,\r\n" +
                    "       T4.VALUE          AS TEST_ITEM_TYPE_NAME,\r\n" +
                    "       T1.TEST_ITEM_SN,\r\n" +
                    "       T2.TEST_ITEM_NAME,\r\n" +
                    "       T1.TEST_RANGE,\r\n" +
                    "       T5.VALUE          AS TEST_RANGE_NAME,\r\n" +
                    "       T1.TEST_UNIT,\r\n" +
                    "       T6.VALUE          AS TEST_UNIT_NAME,\r\n" +
                    "       T1.MAX_VALUE,\r\n" +
                    "       T1.MIN_VALUE,\r\n" +
                    "       COALESCE(T2.UPLOADFILE_FLAG, 'N') UPLOADFILE_FLAG ,\r\n"  + 
                    "	'' AS TEST_VALUE,	--测试值\n" + 
                    "	'' AS TEST_RESULT,--检验结果 \n" + 
                    "	'' AS TEST_RESULT_NAME,--检验结果名称 \n" + 
                    "	'' AS ERROR_CODE,--不良代码 \n" + 
                    "	'' AS ERROR_CODE_NAME,--不良代码名称,新接口根据ERROR_CODE获取再放进来 \n" + 
                    "	'' AS MEMO,--备注 \n" + 
                    "	'' AS TEST_IMAGE,--图片,是个ID(966ca47488d94092917d99480b105c78) 需要重新找出来 \n" + 
                    "	'' AS IMAGE_LIST   \r\n" +
                    "  from T_QM_TEST_ITEM_SETTING_SUB T1\r\n" +
                    "  LEFT JOIN T_QM_TEST_ITEM T2\r\n" +
                    "    ON T1.TEST_ITEM_SN = T2.TEST_ITEM_SN\r\n" +
                    "   AND T1.DATA_AUTH = T2.DATA_AUTH\r\n" +
                    "  LEFT JOIN T_QM_TEST_ITEM_SETTING t3\r\n" +
                    "    on t1.ITEM_SETTING_ID = t3.id\r\n" +
                    "  LEFT JOIN SY_DICT_VAL T4\r\n" +
                    "    ON T4.DICT_CODE = 'TEST_ITEM_TYPE'\r\n" +
                    "   AND T4.CODE = T2.TEST_ITEM_TYPE\r\n" +
                    "  LEFT JOIN SY_DICT_VAL T5\r\n" +
                    "    ON T5.DICT_CODE = 'TEST_RANGE'\r\n" +
                    "   AND T5.CODE = T1.TEST_RANGE\r\n" +
                    "  LEFT JOIN SY_DICT_VAL T6\r\n" +
                    "    ON T6.DICT_CODE = 'TEST_UNIT'\r\n" +
                    "   AND T6.CODE = T1.TEST_UNIT\r\n" +
                    " WHERE T3.TEST_STEP = '4'\r\n" +
                    "   AND T3.DATA_AUTH = ? \r\n" +
                    "   AND T3.ITEM_MODEL = ? \r\n" +
                    "   AND T3.ITEM_CODE_ID = ? ";
            proList = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{dataAuth, itemModel, itemCodeId});
        }
        return proList;
    }
    
    /**
     * @Description: 获取FAI默认项目（产品料号/物料料号）
     */
    public static List<Map<String, Object>> getFAIDefaultTestItemIdInfo(String dataAuth, String itemCodeId) {
        List<Map<String, Object>> proList = new ArrayList<Map<String, Object>>();

        String sql = "select \r\n" +
                "       T2.TEST_ITEM_TYPE,\r\n" +
                "       T4.VALUE          AS TEST_ITEM_TYPE_NAME,\r\n" +
                "       T1.TEST_ITEM_SN,\r\n" +
                "       T2.TEST_ITEM_NAME,\r\n" +
                "       T1.TEST_RANGE,\r\n" +
                "       T5.VALUE          AS TEST_RANGE_NAME,\r\n" +
                "       T1.TEST_UNIT,\r\n" +
                "       T6.VALUE          AS TEST_UNIT_NAME,\r\n" +
                "       T1.MAX_VALUE,\r\n" +
                "       T1.MIN_VALUE,\r\n" +
                "       COALESCE(T2.UPLOADFILE_FLAG, 'N') UPLOADFILE_FLAG ,\r\n" + 
                "	'' AS TEST_VALUE,	--测试值\n" + 
                "	'' AS TEST_RESULT,--检验结果 \n" + 
                "	'' AS TEST_RESULT_NAME,--检验结果名称 \n" + 
                "	'' AS ERROR_CODE,--不良代码 \n" + 
                "	'' AS ERROR_CODE_NAME,--不良代码名称,新接口根据ERROR_CODE获取再放进来 \n" + 
                "	'' AS MEMO,--备注 \n" + 
                "	'' AS TEST_IMAGE,--图片,是个ID(966ca47488d94092917d99480b105c78) 需要重新找出来 \n" + 
                "	'' AS IMAGE_LIST   \r\n" +
                "  from T_QM_TEST_ITEM_SETTING_SUB T1\r\n" +
                "  LEFT JOIN T_QM_TEST_ITEM T2\r\n" +
                "    ON T1.TEST_ITEM_SN = T2.TEST_ITEM_SN\r\n" +
                "   AND T1.DATA_AUTH = T2.DATA_AUTH\r\n" +
                "  LEFT JOIN T_QM_TEST_ITEM_SETTING t3\r\n" +
                "    on t1.ITEM_SETTING_ID = t3.id\r\n" +
                "  LEFT JOIN SY_DICT_VAL T4\r\n" +
                "    ON T4.DICT_CODE = 'TEST_ITEM_TYPE'\r\n" +
                "   AND T4.CODE = T2.TEST_ITEM_TYPE\r\n" +
                "  LEFT JOIN SY_DICT_VAL T5\r\n" +
                "    ON T5.DICT_CODE = 'TEST_RANGE'\r\n" +
                "   AND T5.CODE = T1.TEST_RANGE\r\n" +
                "  LEFT JOIN SY_DICT_VAL T6\r\n" +
                "    ON T6.DICT_CODE = 'TEST_UNIT'\r\n" +
                "   AND T6.CODE = T1.TEST_UNIT\r\n" +
                " WHERE T3.TEST_STEP = '4'\r\n" +
                "   AND T3.DATA_AUTH = ? \r\n" +
                "   AND T3.SETTING_TYPE IN ('4','0') \r\n" +
                "   AND T3.ITEM_CODE_ID = ? ";
        proList = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{dataAuth, itemCodeId});
        return proList;
    }
	
    /**
     * @Description: 获取FAI默认项目
     */
    public  List<Map<String, Object>> getFAIDefaultTestItem(String dataAuth) {
        String sql = "SELECT T.TEST_ITEM_TYPE,\r\n" +
                "       T2.VALUE         AS TEST_ITEM_TYPE_NAME,\r\n" +
                "       T.TEST_ITEM_SN,\r\n" +
                "       T.TEST_ITEM_NAME,\r\n" +
                "       T.TEST_RANGE,\r\n" +
                "       T3.VALUE         AS TEST_RANGE_NAME,\r\n" +
                "       T.TEST_UNIT,\r\n" +
                "       T4.VALUE         AS TEST_UNIT_NAME,\r\n" +
                "       T.MAX_VALUE,\r\n" +
                "       T.MIN_VALUE,\r\n" +
                "       COALESCE(T.UPLOADFILE_FLAG, 'N') UPLOADFILE_FLAG,	" + 
                "	'' AS TEST_VALUE,	--测试值\n" + 
                "	'' AS TEST_RESULT,--检验结果 \n" + 
                "	'' AS TEST_RESULT_NAME,--检验结果名称 \n" + 
                "	'' AS ERROR_CODE,--不良代码 \n" + 
                "	'' AS ERROR_CODE_NAME,--不良代码名称,新接口根据ERROR_CODE获取再放进来 \n" + 
                "	'' AS MEMO,--备注 \n" + 
                "	'' AS TEST_IMAGE,--图片,是个ID(966ca47488d94092917d99480b105c78) 需要重新找出来 \n" + 
                "	'' AS IMAGE_LIST   \r\n" +
                "  FROM T_QM_TEST_ITEM T\r\n" +
                "  LEFT JOIN SY_DICT_VAL T2\r\n" +
                "    ON T2.DICT_CODE = 'TEST_ITEM_TYPE'\r\n" +
                "   AND T2.CODE = T.TEST_ITEM_TYPE\r\n" +
                "  LEFT JOIN SY_DICT_VAL T3\r\n" +
                "    ON T3.DICT_CODE = 'TEST_RANGE'\r\n" +
                "   AND T3.CODE = T.TEST_RANGE\r\n" +
                "  LEFT JOIN SY_DICT_VAL T4\r\n" +
                "    ON T4.DICT_CODE = 'TEST_UNIT'\r\n" +
                "   AND T4.CODE = T.TEST_UNIT\r\n" +
                " WHERE T.TEST_STEP = '4'\r\n" +
                "   AND T.DATA_AUTH = ?\r\n" +
                "   AND T.IS_DEFAULT='Y'";
        return ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{dataAuth});
    }
    
    /**
     * @Description: 获取FAI prosn项目
     */
    public List<Map<String, Object>> getFAIProSnTestItemInfo(String dataId, String proSn) {
        String sql = "SELECT T.DATA_AUTH,T.DEPT_ID,T.CREATE_USER,T.CREATE_TIME,"
                + " T1.ID,T.TEST_ITEM_TYPE,T2.VALUE AS TEST_ITEM_TYPE_NAME,T.TEST_ITEM_SN,"
                +
                " T.TEST_ITEM_NAME,T.TEST_RANGE,T3.VALUE AS TEST_RANGE_NAME,T.TEST_UNIT,T4.VALUE AS TEST_UNIT_NAME," +
                " T.MAX_VALUE,T.MIN_VALUE,T.TEST_FILE,T.TEST_IMAGE, \r\n" +
                "        T.TEST_VALUE,T.ERROR_CODE,T.TEST_RESULT,T5.ERROR_NAME,\r\n" +
                "       COALESCE(T1.UPLOADFILE_FLAG, 'N') UPLOADFILE_FLAG ,\n" + 
                "				T4.VALUE AS TEST_RESULT_NAME,--检验结果名称 \n" + 
                "				--良品数,暂未找到此字段 \n" + 
                "				 '' AS ERROR_CODE_NAME,--不良代码名称,新接口根据ERROR_CODE获取再放进来 \n" + 
                "				T.MEMO,--备注 \n" + 
                "				'' AS IMAGE_LIST \r\n" +
                "                FROM T_QM_FAI_SN_ITEM T  " +
                "                LEFT JOIN T_QM_TEST_ITEM T1\r\n" +
                "                ON T.TEST_ITEM_SN = T1.TEST_ITEM_SN\r\n" +
                "                AND T.DATA_AUTH = T1.DATA_AUTH\r\n" +
                "                LEFT JOIN SY_DICT_VAL T2  \r\n" +
                "                ON T2.DICT_CODE='TEST_ITEM_TYPE'  \r\n" +
                "                AND T2.CODE=T.TEST_ITEM_TYPE  \r\n" +
                "                LEFT JOIN SY_DICT_VAL T3  \r\n" +
                "                ON T3.DICT_CODE='TEST_RANGE'  \r\n" +
                "                AND T3.CODE=T.TEST_RANGE  \r\n" +
                "                LEFT JOIN SY_DICT_VAL T4  \r\n" +
                "                ON T4.DICT_CODE='TEST_UNIT'  \r\n" +
                "                AND T4.CODE=T.TEST_UNIT \r\n" +
                "                LEFT JOIN T_CO_ERROR_CODE T5 \r\n" +
                "                ON T5.ERROR_CODE=T.ERROR_CODE \r\n" +
                "                AND T5.DATA_AUTH=T.DATA_AUTH \r\n" +
                "                 WHERE T.DOC_ID=? AND T.PRO_SN=?";
        return ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{dataId, proSn});
    }
}

package moredev.pdainfo.qcmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.i18n.MessageSource;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.util.log.TableOperateLoger;

import moredev.productionctrl.productioncontrol.wipxraycheck.util.McFileUtil;
import moredev.qmsinfo.faimodule.model.entity.QmFaiDocInfo;
import moredev.qmsinfo.faimodule.model.entity.QmFaiSnInfo;
import moredev.qmsinfo.faimodule.model.entity.QmFaiSnItem;
import moredev.qmsinfo.qualityrestriction.dao.BussFAIInspection;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import com.more.fw.api.http.IHttpService;

/**
 *
  * 首检检验保存
 * @author 李长斌
 * 2024-11-06
 */
public class SaveInitCheckDetailImpl implements IHttpService<Object> {

	private static final Logger logger = LoggerFactory.getLogger(SaveInitCheckDetailImpl.class);
	
	@Override
	public Object exeFunc(IHttpServiceContext context) {
		String params = context.parseRequestBodyAsJson();
		HashMap<String, Object> paramsMap = new Gson().fromJson(params, new TypeToken<HashMap<String, Object>>() {
		}.getType());
		// 用户名
		String name = paramsMap.get("name").toString();
		// 语言
		String languageType = paramsMap.get("languageType").toString();
		// 组织机构
		String dataAuth = paramsMap.get("dataAuth").toString();
		String userId = paramsMap.get("userId").toString();
		//http://190.160.2.126:40018/n2base/webmvc/api/FAIInfo/examineProFAIInspection?
//		docId=fdadac00551e4507e053d102a0becbca&testResult=1&proSn=A2023060901

		// 单据ID=fdadac00551e4507e053d102a0becbca
		String docId = paramsMap.get("docId").toString();
		// itemSn=proSn=A2023060901
		String itemSn = paramsMap.get("itemSn").toString();
		// testResult 检验结果 全OK为1 有个NG则为2
		String testResult = paramsMap.get("testResult").toString();
		// insItems 数组
		String itemString = paramsMap.get("insItems").toString();
		
		 MessageSource messageSource = ServiceFacade.getMessageSource();
	        try {
	        	//判断好像没用
//	            if (testResult.equals("OK")) {
//	                testResult = "1";
//	            } else if (testResult.equals("NG")) {
//	                testResult = "2";
//	            }
	        	JSONObject jsonObject = new JSONObject(params); 
				JSONArray jsonArray = jsonObject.getJSONArray("insItems");
//				
	            int checkItemFile = BussFAIInspection.checkFAITestItem(docId, itemSn);
	            if (checkItemFile == 0) {
	                // 不存在检验项目表里 新增
	                for (int i = 0; i < jsonArray.length(); i++) {
	                	JSONObject itemObject = jsonArray.getJSONObject(i);
	                    QmFaiSnItem qmFaiSnItem = new QmFaiSnItem();
	                    String maxValue = itemObject.optString("MAX_VALUE","");
	                    String minValue = itemObject.optString("MIN_VALUE","");
	                    if (minValue.equals("")) {
	                    	 qmFaiSnItem.setMinValue(null);
						}else {
							 qmFaiSnItem.setMinValue(new BigDecimal(minValue));
						}
	                    String testItemSn = itemObject.optString("TEST_ITEM_SN","");
	                    String testValue = itemObject.optString("TEST_VALUE","");
	                    if (StrKit.isNotBlank(maxValue)) {
	                        qmFaiSnItem.setMaxValue(maxValue);
	                    }
//	                    if (StrKit.isNotBlank(minValue)) {
	                    
//	                        qmFaiSnItem.setMinValue(minValue);
//	                    }
	                    if (StrKit.isNotBlank(testItemSn)) {
	                        qmFaiSnItem.setTestItemSn(testItemSn);
	                    }
	                    if (StrKit.isNotBlank(testValue)) {
	                        qmFaiSnItem.setTestValue(testValue);
	                    }

	                    qmFaiSnItem.setDocId(docId);
	                    if(StrKit.isNotBlank(itemObject.optString("ERROR_CODE",""))) {
//	                    	JSONArray errorCodeArray = itemObject.getJSONArray("ERROR_CODE");
//	                        //String errorCodeList = jsonObject.getString("ERROR_CODE");
//	                        if (errorCodeArray!=null && !errorCodeArray.isEmpty()) {
//	                            qmFaiSnItem.setErrorCode(StrKit.toString(errorCodeArray.get(0)));
//	                         }
	                        
	                        String errorCode = itemObject.optString("ERROR_CODE","");
                            qmFaiSnItem.setErrorCode(errorCode);

	                   }
	                    qmFaiSnItem.setProSn(itemSn.trim());
	                    qmFaiSnItem.setTestItemName(itemObject.optString("TEST_ITEM_NAME",""));
	                    qmFaiSnItem.setTestItemType(itemObject.optString("TEST_ITEM_TYPE",""));
	                    qmFaiSnItem.setTestRange(itemObject.optString("TEST_RANGE",""));
	                    qmFaiSnItem.setTestUnit(itemObject.optString("TEST_UNIT",""));
	                    qmFaiSnItem.setTestResult(itemObject.optString("TEST_RESULT",""));
	                    qmFaiSnItem.setDataAuth(dataAuth);
	                    qmFaiSnItem.setCreateUser(userId);
//	                    // TODO... 附件
//	                    // 文件  wispda无文件
//	                    JSONArray fileList = itemObject.getJSONArray("ITEM_FILE");
//	        			if (fileList!=null && fileList.length() > 0) {
//	        				String fileGroupId = IdKit.fastSimpleUUID();
//	        				for (int j = 0; j < fileList.length(); j++) {
//	        					JSONObject fileJsonObject = fileList.getJSONObject(j);
//	        					String fileId = fileJsonObject.getString("id");
//	        					McFileUtil.updateFileGroupId(fileGroupId, fileId);
//	        				}
//	        				qmFaiSnItem.setTestFile(fileGroupId);
//	        			}
	                    
	                    // 图片
	                    if (itemObject.has("IMG_LIST_ID")) {
	                    	String imgGroupId = IdKit.simpleUUID();
	                    	// 获取JSONArray对象
	                        JSONArray imgListIdArray = itemObject.getJSONArray("IMG_LIST_ID");
	                    	for (int j = 0; j < imgListIdArray.length(); j++) {
	        					String imgId = imgListIdArray.optString(j,"");
	        					if (!imgId.equals("")) {
	        						McFileUtil.updateFileGroupId(imgGroupId, imgId);
								}
	        				}
	        				qmFaiSnItem.setTestImage(imgGroupId);
						}

//	        			// 图片
//	                    JSONArray imgList = itemObject.getJSONArray("IMG_LIST");
//	        			if (imgList!=null && imgList.length() > 0) {
//	        				String imgGroupId = IdKit.fastSimpleUUID();
//	        				for (int j = 0; j < imgList.length(); j++) {
//	        					JSONObject imgJsonObject = imgList.getJSONObject(j);
//	        					String imgId = imgJsonObject.getString("id");
//	        					McFileUtil.updateFileGroupId(imgGroupId, imgId);
//	        				}
//	        				qmFaiSnItem.setTestImage(imgGroupId);
//	        			}
	                    saveFAIInspectionExamineItem(qmFaiSnItem,dataAuth,userId,name);
	                }
	//出问题
	                // 检验单中是否已经存在产品SN
	                int checkSnFile = BussFAIInspection.checkFAIOutSn(docId, itemSn);
	                if (checkSnFile == 0) {
	                    // 保存检验单产品SN信息
	                    QmFaiDocInfo faiDocInfo = BussFAIInspection.getFAIDocInfo(docId);
	                    QmFaiSnInfo qmFaiSnInfo = new QmFaiSnInfo();
	                    qmFaiSnInfo.setAreaId(faiDocInfo.getAreaId());
	                    qmFaiSnInfo.setDocId(docId);
	                    qmFaiSnInfo.setMoNumberId(faiDocInfo.getMoNumberId());
	                    qmFaiSnInfo.setMoNumber(faiDocInfo.getMoNumber());
	                    qmFaiSnInfo.setProSn(itemSn);
	                    saveFAISnInfo(qmFaiSnInfo,dataAuth,userId,name);
	                }
	            } else {
	                //存在检验项目表里 修改
	                BussFAIInspection.delFAIInspectionSnItemInfo(docId, itemSn);
	                for (int i = 0; i < jsonArray.length(); i++) {
	                    JSONObject itemObject = jsonArray.getJSONObject(i);
	                    QmFaiSnItem qmFaiSnItem = new QmFaiSnItem();
	                    qmFaiSnItem.setDocId(docId);
	                    String maxValue = itemObject.optString("MAX_VALUE","");
//	                    BigDecimal minValue = itemObject.getBigDecimal("MIN_VALUE");
	                    String minValue = itemObject.optString("MIN_VALUE","");
	                    if (minValue.equals("")) {
	                    	 qmFaiSnItem.setMinValue(null);
						}else {
							 qmFaiSnItem.setMinValue(new BigDecimal(minValue));
						}
	                    
	                    String testValue = itemObject.optString("TEST_VALUE","");
	                    if (StrKit.isNotBlank(maxValue)) {
	                        qmFaiSnItem.setMaxValue(maxValue);
	                    }
//	                    if (StrKit.isNotBlank(minValue)) {
//	                        qmFaiSnItem.setMinValue(minValue);
//	                    }
	                    if (StrKit.isNotBlank(testValue)) {
	                        qmFaiSnItem.setTestValue(testValue);
	                    }
	                    
	                    
	                    if(StrKit.isNotBlank(itemObject.optString("ERROR_CODE",""))) {
//	                    	JSONArray errorCodeArray = itemObject.getJSONArray("ERROR_CODE");
//	                         //String errorCodeList = jsonObject.getString("ERROR_CODE");
//	                        // 2024-04-25，林逸轩，#38680，增加非空判断防止首件检验保存时报错
//	                    	if (errorCodeArray!=null && !errorCodeArray.isEmpty()) {
//	                            qmFaiSnItem.setErrorCode(StrKit.toString(errorCodeArray.get(0)));
//	                        }
	                    	
	                         String errorCode = itemObject.optString("ERROR_CODE","");
	                            qmFaiSnItem.setErrorCode(errorCode);
	                    }
	                    qmFaiSnItem.setProSn(itemSn.trim());
	                    qmFaiSnItem.setTestItemName(itemObject.optString("TEST_ITEM_NAME",""));
	                    qmFaiSnItem.setTestItemType(itemObject.optString("TEST_ITEM_TYPE",""));
	                    qmFaiSnItem.setTestRange(itemObject.optString("TEST_RANGE",""));
	                    qmFaiSnItem.setTestUnit(itemObject.optString("TEST_UNIT",""));
	                    qmFaiSnItem.setTestResult(itemObject.optString("TEST_RESULT",""));
	                    qmFaiSnItem.setTestItemSn(itemObject.optString("TEST_ITEM_SN",""));
	                    qmFaiSnItem.setDataAuth(dataAuth);
	                    qmFaiSnItem.setCreateUser(userId);
//	                    // TODO... 附件
//	                    // 文件  wispda无文件
//	                    JSONArray fileList = itemObject.getJSONArray("ITEM_FILE");
//	        			if (fileList !=null && fileList.length() > 0) {
//	        				String fileGroupId = IdKit.simpleUUID();
//	        				for (int j = 0; j < fileList.length(); j++) {
//	        					JSONObject fileJsonObject = fileList.getJSONObject(j);
//	        					String fileId = fileJsonObject.getString("id");
//	        					McFileUtil.updateFileGroupId(fileGroupId, fileId);
//	        				}
//	        				qmFaiSnItem.setTestFile(fileGroupId);
//	        			}

	                    if (itemObject.has("IMG_LIST_ID")) {
	                    	String imgGroupId = IdKit.simpleUUID();
	                    	// 获取JSONArray对象
	                        JSONArray imgListIdArray = itemObject.getJSONArray("IMG_LIST_ID");
	                    	for (int j = 0; j < imgListIdArray.length(); j++) {
	                    		String imgId = imgListIdArray.optString(j,"");
	        					if (!imgId.equals("")) {
	        						McFileUtil.updateFileGroupId(imgGroupId, imgId);
	        					}
	        				}
	        				qmFaiSnItem.setTestImage(imgGroupId);
						}
	        			// 图片
//	                    JSONArray imgList = itemObject.getJSONArray("IMG_LIST_ID");
//	        			if (imgList !=null && imgList.length() > 0) {
//	        				String imgGroupId = IdKit.simpleUUID();
//	        				for (int j = 0; j < imgList.length(); j++) {
//	        					JSONObject imgJsonObject = imgList.getJSONObject(j);
//	        					String imgId = imgJsonObject.getString("id");
//	        					McFileUtil.updateFileGroupId(imgGroupId, imgId);
//	        				}
//	        				qmFaiSnItem.setTestImage(imgGroupId);
//	        			}
	                    
//	                    String []imgArray=JSONObject.getNames("IMG_LIST_ID");
//	                    return 
//	                    if (imgArray !=null && imgArray.length > 0) {
//	        				String imgGroupId = IdKit.simpleUUID();
//	        				for (int j = 0; j < imgArray.length; j++) {
//	        					String imgId = imgArray[j];
//	        					McFileUtil.updateFileGroupId(imgGroupId, imgId);
//	        				}
//	        				qmFaiSnItem.setTestImage(imgGroupId);
//	        			}
	                    	
//	                    ArrayList<String> imgList=itemObject.getNames("IMG_LIST_ID");
	                    
//	                    ArrayList<String> imgList=new ArrayList<String>();
//	    				Object imageObject = itemObject.optString("IMG_LIST_ID","");
//	    				if (imageObject!=null) {
//	    					//图片ID
//	    					String imageId=imageObject.toString();
//	    					if (StrKit.isNotEmpty(imageId)) {
//	    						
//	    						List<Map<String, Object>> imageInfoList=getImageInfo(imageId);
//	    						//一个id对应多条数据,一个图片一行数据
//	    						if (imageInfoList!=null && imageInfoList.size()>0) {
//	    							for (int j = 0; j < imageInfoList.size(); j++) {
//	    								Object pathObject = imageInfoList.get(j).get("PATH");
//	    								if (pathObject!=null) {
//	    									//原始图片路径 有问题
//	    									String path=pathObject.toString();
//	    									if (StrKit.isNotEmpty(path)) {
//	    										//需要转换为浏览器可以直接访问到的URL
//	    										String realPath = ServiceFacade.getStorageService().getOpenFileUrl(path);
//	    										imgList.add(realPath);
//	    										System.out.println("realPath="+realPath);
////	    										itemMap.put("IMAGE_LIST", imgList);
//	    									}
//	    								}
//	    							}
////	    							Object pathObject = imageInfoList.get(0).get("PATH");
////	    							if (pathObject!=null) {
////	    								//原始图片路径 有问题
////	    								String path=pathObject.toString();
////	    								if (StrKit.isNotEmpty(path)) {
////	    									//需要转换为浏览器可以直接访问到的URL
////	    									String realPath = ServiceFacade.getStorageService().getOpenFileUrl(path);
////	    									System.out.println("realPath="+realPath);
////	    									itemMap.put("IMAGE_LIST", realPath);
////	    								}
////	    							}
//	    						}
//	    						itemMap.put("IMAGE_LIST", imgList);
//	    					}
//	    				}
	                    saveFAIInspectionExamineItem(qmFaiSnItem,dataAuth,userId,name);
	                }
	            }
	            editFAIInspectionSnInfo(docId, itemSn, testResult,userId);
	            // 修改首件检验单信息
	            //2024.4.24 hesh 修复bug 38675
	            editExamineFAIInfo(docId, "2", null,dataAuth,userId,name);
	            return Result.success(messageSource.getProText("检验成功", "default_module"));
	        } catch (Exception e) {
//	            // TODO: handle exception
	        	logger.error("检验失败："+ this.getClass(),e);
//	        	System.out.println("eeee:"+e.getMessage());
	            return Result.fail(messageSource.getProText("检验失败", "default_module"));
	        }
	}
	
    /**
     * @Description:修改产品SN信息 检验结果
     * @Author: yy
     * @ChangeLog: 2021-7-26 yy 创建方法
     */
    public  void editFAIInspectionSnInfo(String docId, String proSn, String testResult,String userId) {
        try {
            DaoSupport daoSupport = ServiceFacade.getDaoSupport();
            String sql = "SELECT * FROM T_QM_FAI_SN_INFO WHERE DOC_ID= ? and PRO_SN=?";
            QmFaiSnInfo qmFaiSnInfo = daoSupport.queryForBean(sql, new Object[]{docId, proSn}, QmFaiSnInfo.class);
            qmFaiSnInfo.setTestUser(userId);
            qmFaiSnInfo.setTestTime(new Date());
            qmFaiSnInfo.setTestResult(testResult);
            daoSupport.update(qmFaiSnInfo);
        } catch (Exception e) {
            logger.error("修改产品SN信息  检验结果错误：" + e);
        }
    }
    
    /**
     * @Description:修改首件检验单信息
     * @Author: yy
     * @ChangeLog: 2021-7-27 yy 创建方法
     */
    public static void editExamineFAIInfo(String dataId, String status, String testResult,String dataAuth,String userId,String userName) throws JsonProcessingException {
        QmFaiDocInfo qmFaiDocInfo = ServiceFacade.getDaoSupport().find(dataId, QmFaiDocInfo.class);
        qmFaiDocInfo.setTestResult(testResult);
        qmFaiDocInfo.setDocStatus(status);
        ServiceFacade.getDaoSupport().update(qmFaiDocInfo);
        TableOperateLoger.SaveTablerOperateLog(qmFaiDocInfo.getClass().getAnnotation(Table.class).value(), dataAuth,
        		userId, userName, "1", JsonKit.toJson(qmFaiDocInfo),
                "moredev.pdainfo.qcmode.port.http.SaveInitCheckDetailImpl", qmFaiDocInfo.getId(), "1");
    }
    
    /**
     * @Description:保存产品检验项目
     * @Author: yy
     * @ChangeLog: 2021-7-26 yy 创建方法
     */
    public static void saveFAIInspectionExamineItem(QmFaiSnItem qmFaiSnItem,String dataAuth,String userId,String userName) {
        try {
            QmFaiSnItem insert = ServiceFacade.getDaoSupport().insert(qmFaiSnItem);
            TableOperateLoger.SaveTablerOperateLog(insert.getClass().getAnnotation(Table.class).value(), dataAuth,
            		userId, userName, "2", JsonKit.toJson(insert),
                    "moredev.pdainfo.qcmode.port.http.SaveInitCheckDetailImpl", insert.getId(), "1");
        } catch (Exception e) {
            // TODO: handle exception
            logger.error("保存产品检验项目：" + e);
        }
    }
    
    /**
     * @Description:保存首件检验单产品SN信息
     * @Author: yy
     * @ChangeLog: 2021-9-30 yy 创建方法
     */
    public static void saveFAISnInfo(QmFaiSnInfo qmFaiSnInfo,String dataAuth,String userId,String userName) {
        try {
            QmFaiSnInfo insert = ServiceFacade.getDaoSupport().insert(qmFaiSnInfo);
            TableOperateLoger.SaveTablerOperateLog(insert.getClass().getAnnotation(Table.class).value(), dataAuth,
            		userId, userName, "2", JsonKit.toJson(insert),
                    "moredev.pdainfo.qcmode.port.http.SaveInitCheckDetailImpl", insert.getId(), "1");
        } catch (Exception e) {
            // TODO: handle exception
            logger.error("保存首件检验单产品SN信息错误：" + e);
        }
    }
}
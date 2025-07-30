package moredev.common.cls;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.more.fw.api.orm.DaoSupport;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.sun.tools.classfile.Annotation.element_value;

public class  PdaPrintHelper{
	    private static DaoSupport daoSupport=ServiceFacade.getDaoSupport();

	    @SuppressWarnings({"unchecked", "rawtypes"})
	    public Map<String,Object> getLabelDetailInfo(String labelId, String inputStr, String dataAuth,String name) {
	        Map mMainInfo = getLabelInfo(labelId);
	        if (mMainInfo == null) return null;
	        Map labelDataSource = getLabelDataSource(labelId);
	        if (null == labelDataSource) {
	        	 return null;
			}
	        String sourceSql = StrKit.toString(labelDataSource.get("sql_text"));
	        List<Map<String,Object>> mResultList = getLabelResultData(sourceSql, inputStr, dataAuth);
	        List<Map<String,Object>> mDataMapList = getLabelDataMap(labelId);
	        List<Map<String,Object>> mDataList = new ArrayList<Map<String,Object>>();
	        if (mResultList != null && mResultList.size() > 0) {
	            mResultList.forEach(mResult -> {
	                Map<String,Object> mMap = new HashMap<String,Object>();
	                mDataMapList.forEach(mData -> {
	                    if(StrKit.toString(mData.get("DATA_ITEMS_NAME")).trim().equals("拆分人员")) {
	                        mMap.put((String) mData.get("DATA_ITEMS_NAME"), name);
	                     }else if(mData.get("DATA_ITEMS_NAME").equals("拆分时间")) {
	                    	 mMap.put((String) mData.get("DATA_ITEMS_NAME"), DateKit.formatDateTime(DateKit.currentTime()));
	                     }else {
	                    	 mMap.put((String) mData.get("DATA_ITEMS_NAME"), StrKit.toString(mResult.get(mData.get("COLUMN_NAME"))));
	                     }
	                });
	                mDataList.add(mMap);
	            });
	            Map mResultMap = new HashMap(); 
		        mResultMap.put("labelData", mMainInfo);
		        mResultMap.put("resultList", mDataList);
		        return mResultMap;
	        }else {
				return null;
			}
	       
	    }
	    
	    /**
	     * @Description: 获取模版数据源语句
	     * @Param:
	     * @return:
	     * @Author:caojf
	     * @Date:
	     */
	    @SuppressWarnings({"rawtypes"})
	    public Map getLabelDataSource(String labelId) {
	        String sql = "select code_alias, num_alias, sql_text " +
	                "  from t_co_label_datasource " +
	                " where template_id = ? ";
	        return daoSupport.queryForMap(sql, new Object[]{labelId});
	    }
//
	    /**
	     * @Description: 获取标签主数据
	     * @Param:
	     * @return:
	     * @Author:caojf
	     * @Date:
	     */
	    @SuppressWarnings({ "rawtypes"})
	    public Map getLabelInfo(String labelId) {
	    	//is_doc_flag,
	        String sql = "select id, label_name, labelcss,label_row,label_col,horizontal_spacing,"
	        		+ " vertical_spacing,l_length,l_width,label_length,label_width,label_md5 " +
	                "  from T_CO_LABEL_TEMPLATE " +
	                " where id = ?";
	        return daoSupport.queryForMap(sql, new Object[]{labelId});
	    }
//
	    /**
	     * @Description: 获取模版需要打印的数据
	     * @Param:
	     * @return:
	     * @Author:caojf
	     * @Date:
	     */
	    public List<Map<String,Object>> getLabelResultData(String sourceSql, String inputStr) {
	        if (StrKit.isNotEmpty(sourceSql)) {
	            sourceSql = sourceSql.replace("{参数}", "'" + inputStr + "'").replace(";", "");
	            return daoSupport.queryForMapList(sourceSql);
	        }
	        return null;
	    }
//	    @SuppressWarnings({ "rawtypes"})
//	    public Map getLabelDetailInfo(String labelId, String inputStr) {
//	        return getLabelDetailInfo(labelId,inputStr,"");
//	    }
//
	    /**
	     * @Description: 获取模版需要打印的数据
	     * @Param:
	     * @return:
	     * @Author:caojf
	     * @Date:
	     */
	    public List<Map<String,Object>> getLabelResultData(String sourceSql, String inputStr, String dataAuth) {
	        if (StrKit.isNotEmpty(sourceSql)) {
	            String tempSql = sourceSql;
	            boolean paramError = false;
	            sourceSql = sourceSql.replace("{DATA_AUTH}", "'" + dataAuth + "'");
	            sourceSql = sourceSql.replaceAll("\\{[^{}]+\\}", "?");
	            sourceSql = sourceSql.replace(";", "");
	            String[] tempSqls = sourceSql.split("\\?", -1);
	            int tempLen = tempSqls.length - 1;
	            // 20180710 判断多个参数是否一致的情况
	            List<String> paramList = new ArrayList<String>();
	            Pattern pattern = Pattern.compile("(?<=\\{)(.+?)(?=\\})");
	            Matcher matcher = pattern.matcher(tempSql);
	            while (matcher.find()) {
	                paramList.add(matcher.group(1));
	            }
	            
	            if (paramList.size()==0) {
					return null;
				}
	            
	            if (tempLen != 1) {
	                boolean tempFlag = false;
	                String tempStr = paramList.get(0);
	                for (int i = 1; i < paramList.size(); i++ ) {
	                    String tempStr2 = paramList.get(i);
	                    if (!tempStr.equals(tempStr2)) {
	                        tempFlag = true;
	                        break;
	                    }
	                }
	                if (tempFlag == true) {
	                    paramError = true;
	                }
	            }
	            if(!paramError) {
	                Object[] params = new Object[tempLen];
	                params[0] = inputStr;
	                for (int i = 1; i < tempLen; i++ ) {
	                    params[i] = inputStr;
	                }
	                List<Map<String, Object>> list = daoSupport.queryForMapList(sourceSql, params);
	                for (Map<String, Object> map : list) {
	                	map.put("_KEY", inputStr);
					}
	                return list;
	            }
	        }
	        return null;
	    }
	    
	    /**
	     * @Description: 获取模板字段和数据库字段映射关系
	     * @Param:
	     * @return:
	     * @Author:caojf
	     * @Date:
	     */
	    public List<Map<String,Object>> getLabelDataMap(String labelId) {
	        String sql = "select a.TEMPLATE_ID, " +
	                "       a.column_name, " +
	                "       a.item_alias, " +
	                "       b.data_items_name " +
	                "  from T_CO_LABEL_DATACONFIGURE a " +
	                "  join T_CO_LABEL_DATA_ITEMS b " +
	                "    on a.TEMPLATE_ID = b.template_id " +
	                "   and a.item_alias = b.data_items_alias " +
	                " where a.TEMPLATE_ID =  ?  ";
	        return daoSupport.queryForMapList(sql, new Object[]{labelId});
	    }
	    
	    @SuppressWarnings({"unchecked", "rawtypes"})
	    public Map<String,Object> getLabelDetailInfo(String labelId) {
	        Map mMainInfo = getLabelInfo(labelId);
	        List<Map<String,Object>> mDataList = new ArrayList<Map<String,Object>>();
	        Map mResultMap = new HashMap();
	        mResultMap.put("labelData", mMainInfo);
	        mResultMap.put("resultList", mDataList);
	        return mResultMap;
	    }
}

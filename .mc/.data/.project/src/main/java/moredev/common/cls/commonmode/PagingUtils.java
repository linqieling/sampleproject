package moredev.common.cls.commonmode;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.pager.Pager;
import com.more.fw.api.pager.PagingResult;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

/**
  * 查询分页工具类
 * @author lcb
 * @Date 2022年10月26日
 */
public class PagingUtils {
	 private static final DaoSupport daoSupport = ServiceFacade.getDaoSupport();

	    private Pager pager;
	    private String sql;
	    private Map paraMap;
	    private String orderSql;
	    private int pageCount;
	    private int index;
	    private int pageSize;
	    
	    public String getSql() {
	        return sql;
	    }

	    public void setSql(String sql) {
	        this.sql = sql;
	    }

	    public Map getParaMap() {
	        return paraMap;
	    }

	    public void setParaMap(Map paraMap) {
	        this.paraMap = paraMap;
	    }

	    public String getOrderSql() {
	        return orderSql;
	    }

	    public void setOrderSql(String orderSql) {
	        this.orderSql = orderSql;
	    }
	    
	    public int getPageCount() {
			return pageCount;
		}

		public void setPageCount(int pageCount) {
			this.pageCount = pageCount;
		}

		

	    public PagingUtils() {

	    }

	    public void setPagintaion(String idx, String pSize) {
	        index = StrKit.toInt(idx, -1);
	        pageSize = StrKit.toInt(pSize, 1);
	        if (index < -1) index = 0;
	        if (pageSize <= 0) pageSize = 1;
	        this.index = index;
	        this.pageSize = pageSize;
	    }

	    public List<Map> queryData() {
	        return queryData("RN");
	    }

	    public List<Map> queryData(String idxName) {
	        if (index == 0) return new ArrayList<>();
	        List<Map> countMap = daoSupport.queryForMapList("select count(1) cnt from (" + this.sql + ") t", this.paraMap);
	        //总条数
	        int c_count = StrKit.toInt((String) countMap.get(0).get("CNT"), 0);
	        index = index == -1 ? c_count : index;
	        int c_page = index == -1 ? 1 : (c_count - index) / pageSize + 1;
	        this.pager = new Pager();
	        this.pager.setPageNo(c_page);
	        this.pager.setLimit(pageSize);
	        List<Map> mList = (List<Map>) daoSupport.pageForMapList(this.sql, this.pager, this.paraMap);

	        List<Map> resultList = null;
	        if (mList != null && mList.size() > 0) {
	            mList.stream().forEach(x -> x.put(idxName, index - mList.indexOf(x) - 1));
	            //resultList = mList.stream().filter(x -> StringUtils.toInt(x.get(idxName), 0) <= this.index).collect(Collectors.toList());
	        }
	        resultList = mList;
	        if (resultList == null) resultList = new ArrayList<Map>();
	        return resultList;
	    }
	    
	    public List<Map<String, Object>> queryInfoList() {
	        return queryInfoList("RN");
	    }
	    
	    public List<Map<String, Object>> queryInfoList(String idxName) {
	        if (index == 0) return new ArrayList<>();
	        List<Map> countMap = daoSupport.queryForMapList("select count(1) cnt from (" + this.sql + ") t", this.paraMap);
	        String countString= countMap.get(0).get("CNT").toString();
	        //总条数
	        int c_count = StrKit.toInt(countString, 0);
	        pageCount=c_count;
	        setPageCount(c_count);
	        index = index == -1 ? c_count : index;
	        int c_page = index == -1 ? 1 : (c_count - index) / pageSize + 1;
	        this.pager = new Pager();
	        this.pager.setPageNo(c_page);
	        this.pager.setLimit(pageSize);
	        PagingResult<Map<String, Object>> mList =  daoSupport.pageForMapList(this.sql, this.pager, this.paraMap);
//	        PagingResult<Map<String, Object>> mList =   daoSupport.pageForMapList(this.sql, this.pager);
	        
	        List<Map<String, Object>> resultList = null;
	        if (mList.getItems() != null && mList.getItems().size() > 0) {
	            mList.getItems().stream().forEach(x -> x.put(idxName, index - mList.getItems().indexOf(x) - 1));
	        }
	        resultList = mList.getItems();
	        if (resultList == null) resultList = new ArrayList<Map<String, Object>>();
	        return resultList;
	    }
}

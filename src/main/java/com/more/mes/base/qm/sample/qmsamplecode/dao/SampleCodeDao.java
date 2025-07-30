package com.more.mes.base.qm.sample.qmsamplecode.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.more.fw.api.orm.DaoSupport;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

/**
 * @Title 样本字码公用dao层
 * @Description 样本字码公用dao层
 * @ClassName SampleCodeDao
 * @Author yuqian
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2022-10-18 yuqian 创建类
 */
public class SampleCodeDao {
	public final DaoSupport daoSupport = ServiceFacade.getDaoSupport();
	private final Log log = LogFactory.getLog(this.getClass());
	
	/** 删除样本大小字码
	 * @Description: 
	 * @Param: testStep 检验阶别
	 * @Param: sampleScheme 抽样标准
	 * @Param: dataAuth 组织机构
	 * @Return: 
	 * @Author: yuqian
	 * @ChangeLog: 2020-10-18 yuqian 创建方法
	 */
	
	public void delSampleCode(String testStep,String sampleScheme,String dataAuth){
		String sql = "DELETE FROM T_QM_SAMPLE_CODE T WHERE T.DATA_AUTH=? AND T.TEST_STEP=? AND SAMPLE_SCHEME=? ";
		daoSupport.executeSQL(sql, new Object[] {dataAuth,testStep,sampleScheme});
	}
	
	/**
	 * @Description: 批量保存样本编码数据1
	 * @param dataAuth
	 * @param userId
	 * @param date
	 * @param dataList
	 * @return
	 */
	public Map<String, String> batchSaveSampleCode(String dataAuth,String userId,Date date,String deptId,
			List<Map<String, Object>> dataList,String testStep,String sampleScheme) {
		Map<String, String> resultMap = new HashMap<String, String>();
		try {
			String sql = "insert into t_qm_sample_code(id,create_time,create_user,data_auth,dept_id,column_seq,end_qty,"
					+ "letter,row_seq,sample_scheme,start_qty,test_grade,test_level,test_step) values "
					+ "(?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
			Object[] obj;
			List<Object[]> list = new ArrayList<Object[]>();
			for(Map<String, Object> map : dataList) {
				String endQty = StrKit.toString(map.get("endQty"));
				String startQty = StrKit.toString(map.get("startQty"));
				BigDecimal endQtyBig =StrKit.isNotBlank(endQty)? new BigDecimal(endQty):new BigDecimal(0);
				BigDecimal startQtyBig =StrKit.isNotBlank(startQty)? new BigDecimal(startQty):new BigDecimal(0);

				obj = new Object[] {IdKit.fastSimpleUUID(),date,userId,dataAuth,deptId,map.get("columnSeq"),
						endQtyBig,map.get("letter"),map.get("rowSeq"),sampleScheme,
						startQtyBig,map.get("testGrade"),map.get("testLevel"),testStep};
				list.add(obj);
			}
			daoSupport.executeBatch(sql, list);
			resultMap.put("msg", "1");
			return resultMap;
		} catch (Exception e) {
			e.printStackTrace();
			log.error(e);
			resultMap.put("msg", e.getMessage());
			return resultMap;
		}
	}
}

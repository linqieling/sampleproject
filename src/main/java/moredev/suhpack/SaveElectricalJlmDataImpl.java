package moredev.suhpack;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.http.IHttpService;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.Result;
import com.more.fw.sdk.ServiceFacade;
import moredev.suhclass.equipment.model.entity.ScJlmEm;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import sync.SyncBase;

import java.math.BigDecimal;
import java.util.*;

/**
 *
 * 保存嘉立铭电测信息
 * @author 林茄玲 
 * 2025-09-26
 *
 */
public class SaveElectricalJlmDataImpl implements IHttpService<Object> {

	Logger LOGGER = LoggerFactory.getLogger(this.getClass());
	private static DaoSupport daoSupport = ServiceFacade.getDaoSupport();

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		LOGGER.info("[嘉立铭保存电测信息接口]  ------------------》");
		Map<String, Object> resultMap = new HashMap<String, Object>();
		String dataList = context.parseRequestBodyAsJson();
		try{
			JSONObject jsonObject = (JSONObject) JSONObject.parse(dataList);
			List<ScJlmEm> list = new ArrayList<ScJlmEm>();
			JSONArray jsonArray = JSONArray.parseArray(jsonObject.getString("data"));
			ScJlmEm em;
			for (Object obj : jsonArray) {
				em = new ScJlmEm();
				JSONObject content = (JSONObject) JSONObject.parse(obj.toString());
				em.setId(SyncBase.GetUUid());
				em.setDeptId("5f374e50f4b14de2b43227335901bbf2");
				em.setCreateUser("92cb9e0ea164219de0530c05a0bec331");
				em.setCreateTime(new Date());
				em.setDataAuth("FA174AFF136D496A87B65443D22357E3");
				em.setDataVersion(new Long("0"));
				em.setId(SyncBase.GetUUid());
				em.setSerialNumber(content.getString("serial_number"));
				em.setTestResult(content.getString("test_result"));
				em.setTestDatetime(SyncBase.strParseDate(content.getString("test_datetime")));
				em.setUploadDatetime(SyncBase.strParseDate(content.getString("upload_datetime")));
				em.setUploadPath(content.getString("upload_path"));
				em.setUploadSuccess(content.getString("upload_success"));
				em.setOutputPath(content.getString("output_path"));
				list.add(em);

				//检验是否需要电测过站
				String emSn = content.getString("serial_number");
				String testResult = content.getString("test_result");
				testResult = "PASS".equals(testResult)?"OK":"NG";
				SaveElectricalTestDataImpl saveElectricalTestData = new SaveElectricalTestDataImpl();
				saveElectricalTestData.isVoltage(emSn, testResult, "b31133835e4c428da4e889506626bcec");
			}

			ServiceFacade.getDaoSupport().insertBatch(list);
			resultMap.put("code","1");
			resultMap.put("msg","保存成功");

		}catch (Exception e){
			resultMap.put("code","-1");
			resultMap.put("msg","保存出现异常，请联系MES人员！");
//			LOGGER.error("[保存电测信息接口] 保存出现异常 ------------------》" + SyncBase.printError(e));
		}
		return Result.success(resultMap);
	}

}

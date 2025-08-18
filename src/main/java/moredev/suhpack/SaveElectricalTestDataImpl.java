package moredev.suhpack;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.http.IHttpService;
import moredev.suhclass.equipment.model.entity.ScHbEm;
import com.more.fw.api.result.Result;
import com.more.fw.sdk.ServiceFacade;
import org.springframework.web.bind.annotation.RestController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import sync.SyncBase;

import java.math.BigDecimal;
import java.util.*;

/**
 *
 * 保存电测信息
 * @author 李帝光
 * 2025-07-29
 */
@RestController
public class SaveElectricalTestDataImpl implements IHttpService<Object> {
	Logger LOGGER = LoggerFactory.getLogger(this.getClass());

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		Map<String, Object> resultMap = new HashMap<String, Object>();
		String dataList = context.parseRequestBodyAsJson();
		// LOGGER.info("[保存电测信息接口] 进入接口，参数信息 ---------------》"+dataList);
		try{
			JSONObject jsonObject = (JSONObject) JSONObject.parse(dataList);
			// LOGGER.info("[保存电测信息接口] 开始保存 ------------------》");
			List<ScHbEm> list = new ArrayList<ScHbEm>();
			JSONArray jsonArray = JSONArray.parseArray(jsonObject.getString("data"));
			ScHbEm em;
			for (Object obj : jsonArray) {
				em = new ScHbEm();
				JSONObject content = (JSONObject) JSONObject.parse(obj.toString());
				em.setId(SyncBase.GetUUid());
				em.setDeptId("5f374e50f4b14de2b43227335901bbf2");
				em.setCreateUser("92cb9e0ea164219de0530c05a0bec331");
				em.setCreateTime(new Date());
				em.setDataAuth("FA174AFF136D496A87B65443D22357E3");
				em.setDataVersion(new Long("0"));
				em.setTestId(new BigDecimal(content.getIntValue("ID")));
				em.setCounter(content.getString("COUNTER"));
				em.setTestresult(content.getString("TestResult"));
				em.setOStest(content.getString("O_STest"));
				em.setCondtest(content.getString("CondTest"));
				em.setYuanjiantest(content.getString("YuanjianTest"));
				em.setIrTest(content.getString("IR_Test"));
				em.setAcwtest(content.getString("ACWTest"));
				em.setCondinttest(content.getString("CondIntTest"));
				em.setOsInttest(content.getString("OS_IntTest"));
				em.setIntopentest(content.getString("IntOpenTest"));
				em.setTestcontroler(content.getString("TestControler"));
				em.setTestdate(SyncBase.strParseDate(content.getString("TestDate")));
				em.setTestfilenumber(content.getString("TestFileNumber"));
				em.setTestfilename(content.getString("TestFileName"));
				em.setTemperature(content.getString("Temperature"));
				em.setEquipmentnumber(content.getString("EquipmentNumber"));
				em.setRepair(content.getString("Repair"));
				em.setAppearcheck(content.getString("AppearCheck"));
				em.setCustomname(content.getString("CustomName"));
				em.setOrdernum(content.getString("OrderNum"));
				em.setMaterialcode(content.getString("MaterialCode"));
				em.setItemsValue(content.getString("Items_Value"));
				em.setLeak(content.getString("Leak"));
				em.setHighfreq(content.getString("HighFreq"));
				list.add(em);
			}

			//判断是否为制令单条码



			ServiceFacade.getDaoSupport().insertBatch(list);
			resultMap.put("code","1");
			resultMap.put("msg","保存成功");
			// LOGGER.info("[保存电测信息接口] 保存成功 ------------------》");
		}catch (Exception e){
			resultMap.put("code","-1");
			resultMap.put("msg","保存出现异常，请联系MES人员！");
			LOGGER.error("[保存电测信息接口] 保存出现异常 ------------------》" + SyncBase.printError(e));
		}
		return Result.success(resultMap);
	}


}


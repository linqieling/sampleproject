package moredev.ldgclass.equipment;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.http.IHttpService;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.Result;
import com.alibaba.fastjson.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import moredev.ldgclass.prod.model.entity.AndonInfo;

import sync.SyncBase;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 *
 * IHttpService<T> 根据面板配置的返回值类型（JSON,对象,Xml）自行定义此泛型
 * @author 李帝光
 * 2025-09-05
 */
public class SaveAndonDataImpl implements IHttpService<Object> {
	Logger logger = LoggerFactory.getLogger(this.getClass());

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		String params = context.parseRequestBodyAsJson();
		Map<String, Object> resultMap = new HashMap<>();
		JSONObject jsonObject = (JSONObject) JSONObject.parse(params);

		String type = jsonObject.getString("type");
		// 检查类型是否为空,1新增,2关闭
		if (type == null || type.isEmpty()) {
			resultMap.put("code","2");
			resultMap.put("msg","type不能为空");
			return Result.success(resultMap);
		}

		String andonType = jsonObject.getString("andon_type");
		// 检查安灯类型是否为空
		if (andonType == null || andonType.isEmpty()) {
			resultMap.put("code","2");
			resultMap.put("msg","andonType不能为空");
			return Result.success(resultMap);
		}

		if ("1".equals(type)) {
			// 新增
			resultMap = addAndon(jsonObject);
		} else if ("2".equals(type)) {
			// 关闭
			resultMap = closeAndon(jsonObject);
		}else {
			resultMap.put("code","2");
			resultMap.put("msg","type参数错误");
		}

		return Result.success(resultMap);
	}

	private Map<String, Object> addAndon(JSONObject jsonObject) {
		Map<String, Object> resultMap = new HashMap<>();

		String andonType = jsonObject.getString("andon_type");
		String deviceNo = jsonObject.getString("device_no");
		// 检查设备号是否为空
		if (deviceNo == null || deviceNo.isEmpty()) {
			resultMap.put("code","2");
			resultMap.put("msg","deviceNo不能为空");
			return resultMap;
		}
		deviceNo = "博之旺-"+deviceNo;

		// 检查安灯类型是否为空
		if (andonType == null || andonType.isEmpty()) {
			resultMap.put("code","2");
			resultMap.put("msg","停机类型不能为空");
			return resultMap;
		}

		String ngReason = jsonObject.getString("ng_reason");
		Map<String, Object> andonInfoMap;

		// 安灯类型
		if ("1".equals(andonType)) {
			// 1 常规停机
			if (ngReason == null || ngReason.isEmpty()) {
				ngReason = deviceNo + " 常规停机";
			}
			// 查询设备是否有正在停机的数据,列表为空则没停机，有数据则正在停机
			andonInfoMap = getDeviceAndonStatus(deviceNo,andonType,ngReason);
		} else if ("2".equals(andonType)) {
			// 2 故障停机
			// 检查 ngReason 是否为空
			if (ngReason == null || ngReason.isEmpty()) {
				resultMap.put("code","2");
				resultMap.put("msg","故障停机时，故障原因不能为空");
				return resultMap;
			}
			// 查询设备是否有正在停机的数据,列表为空则没停机，有数据则正在停机
			andonInfoMap = getDeviceAndonStatus(deviceNo,andonType,ngReason);
		} else {
			resultMap.put("code","2");
			resultMap.put("msg","停机类型错误");
			return resultMap;
		}


		if (andonInfoMap!=null && !andonInfoMap.isEmpty()) {
			resultMap.put("code","2");
			resultMap.put("msg","设备正在停机!");
			return resultMap;
		}

		// 数据库事务
		JdbcTransactionManager transactionManager = null;
		JdbcTransactionStatus transactionStatus = null;
		try {
			transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
			transactionStatus = transactionManager.getTransaction();

			String area = "6楼自动机";

			AndonInfo andonInfo = new AndonInfo();
			andonInfo.setStartTime(new Date());
			andonInfo.setArea(area);
			andonInfo.setDeviceNo(deviceNo);
			andonInfo.setPeople(new BigDecimal(1));
			andonInfo.setProblem(ngReason);
			andonInfo.setId(SyncBase.GetUUid());
			andonInfo.setDeptId("5f374e50f4b14de2b43227335901bbf2");
			andonInfo.setCreateUser("92cb9e0ea164219de0530c05a0bec331");
			andonInfo.setCreateTime(new Date());
			andonInfo.setDataAuth("FA174AFF136D496A87B65443D22357E3");
			andonInfo.setDataVersion(Long.valueOf("0"));

			ServiceFacade.getDaoSupport().insert(andonInfo);

			// 提交事务
			transactionManager.commit(transactionStatus);

			resultMap.put("code","1");
			resultMap.put("msg","新增安灯停机数据成功");
		} catch (Exception e) {
			// 回滚事务
			transactionManager.rollback(transactionStatus);
			resultMap.put("code","2");
			resultMap.put("msg","新增安灯停机数据失败");
		}

		return resultMap;
	}

	private Map<String, Object> closeAndon(JSONObject jsonObject) {
		Map<String, Object> resultMap = new HashMap<>();

		String andonType = jsonObject.getString("andon_type");
		String deviceNo = jsonObject.getString("device_no");
		// 检查设备号是否为空
		if (deviceNo == null || deviceNo.isEmpty()) {
			resultMap.put("code","2");
			resultMap.put("msg","deviceNo不能为空");
			return resultMap;
		}
		deviceNo = "博之旺-"+deviceNo;

		// 检查安灯类型是否为空
		if (andonType == null || andonType.isEmpty()) {
			resultMap.put("code","2");
			resultMap.put("msg","停机类型不能为空");
			return resultMap;
		}
		String ngReason = jsonObject.getString("ng_reason");
		Map<String, Object> andonInfoMap;

		// 安灯类型
		String andonTypeStr;
		if ("1".equals(andonType)) {
			// 1 常规停机
			andonTypeStr = "常规停机";
			// 查询设备是否有正在停机的数据,列表为空则没停机，有数据则正在停机
			andonInfoMap = getDeviceAndonStatus(deviceNo,andonType,ngReason);
		} else if ("2".equals(andonType)) {
			// 2 故障停机
			andonTypeStr = "故障停机";
			// 检查 ngReason 是否为空
			if (ngReason == null || ngReason.isEmpty()) {
				resultMap.put("code","2");
				resultMap.put("msg","故障停机时，故障原因不能为空");
				return resultMap;
			}
			// 查询设备是否有正在停机的数据,列表为空则没停机，有数据则正在停机
			andonInfoMap = getDeviceAndonStatus(deviceNo,andonType,ngReason);
		} else {
			resultMap.put("code","2");
			resultMap.put("msg","停机类型错误");
			return resultMap;
		}

		if (andonInfoMap==null || andonInfoMap.isEmpty()) {
			resultMap.put("code","2");
			resultMap.put("msg","设备没有正在停机的数据!");
			return resultMap;
		}

		// 数据库事务
		JdbcTransactionManager transactionManager = null;
		JdbcTransactionStatus transactionStatus = null;
		try {
			transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
			transactionStatus = transactionManager.getTransaction();

			Date nowData = new Date();
			Date startTime = SyncBase.strParseDate(andonInfoMap.get("start_time").toString());
			String id = andonInfoMap.get("id").toString();

			// 计算停机分钟数,保留一位小数
			long diff = nowData.getTime() - startTime.getTime();
			BigDecimal milliseconds = new BigDecimal(diff);
			BigDecimal minutesDecimal = milliseconds.divide(new BigDecimal(60000), 1, RoundingMode.HALF_UP);

			AndonInfo andonInfo = new AndonInfo();
			andonInfo.setId(id);

			// 分钟数小于2分钟，则删除该条数据
			if (minutesDecimal.compareTo(new BigDecimal("1.0")) < 0) {
				ServiceFacade.getDaoSupport().delete(andonInfo);
			} else {
				// 否则更新该条数据
				andonInfo.setEndTime(nowData);
				andonInfo.setEditUser("92cb9e0ea164219de0530c05a0bec331");
				andonInfo.setEditTime(nowData);
				andonInfo.setTotalTime(minutesDecimal);
				andonInfo.setAndonType(andonTypeStr);
				ServiceFacade.getDaoSupport().update(andonInfo);
			}

			// 提交事务
			transactionManager.commit(transactionStatus);

			resultMap.put("code","1");
			resultMap.put("msg","安灯停机结束成功");
		} catch (Exception e) {
			// 回滚事务
			transactionManager.rollback(transactionStatus);
			resultMap.put("code","2");
			resultMap.put("msg","安灯停机结束失败");
		}

		return resultMap;
	}

	/**
	 * 查询设备是否有正在停机的数据
	 * @param deviceNo
	 * @return
	 */
	private Map<String, Object> getDeviceAndonStatus(String deviceNo,String andonType,String ngReason) {
		Map<String, Object> andonInfoMap = new HashMap<String, Object>();
		// 1 常规停机
		if ("1".equals(andonType)) {
			String sql = "SELECT start_time,id FROM t_andon_info WHERE device_no = ? AND end_time IS NULL LIMIT 1";
			andonInfoMap = ServiceFacade.getDaoSupport().queryForMap(sql, new Object[]{deviceNo});
		}
		// 2 故障停机
		else if ("2".equals(andonType)) {
			String sql = "SELECT start_time,id FROM t_andon_info WHERE device_no = ? AND end_time IS NULL AND problem = ? LIMIT 1";
			andonInfoMap = ServiceFacade.getDaoSupport().queryForMap(sql, new Object[]{deviceNo,ngReason});
		}
		return andonInfoMap;
	}

}

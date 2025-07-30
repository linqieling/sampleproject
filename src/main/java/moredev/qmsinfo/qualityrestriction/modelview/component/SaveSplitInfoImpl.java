
package moredev.qmsinfo.qualityrestriction.modelview.component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.json.JSONObject;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.NumberKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.qmsinfo.qualityrestriction.dao.InspectionDao;
import moredev.qmsinfo.qualityrestriction.model.entity.QmInspectParentInfo;

/**
 * 
 * @ClassName: SaveSplitInfoImpl
 * @Description: 品质检验的筛选的拆分操作功能 948fb385a20c4085bb30d567446b4d87
 * @author wangxiang
 * @date 2022-11-16 19:10:06
 */
public class SaveSplitInfoImpl implements FuncService {
	@Override
	public <T> T exeFunc(ModelRequestContext context) {
		HttpServletRequest request = context.getRequest();
		// 表单数据
		String jsonStr = context.getRequestPostData(request);
		// 参数据校验
		JSONObject jsonObject = null;
		if (!StrKit.isEmpty(jsonStr)) {
			jsonObject = new JSONObject(jsonStr);
		} else {
			return (T) Result.fail(ServiceFacade.getMessageSource().getProText("参数不能为空", "default_module"));
		}

		// 选择的数据id
		String sId = jsonObject.optString("parId");
		// SN编号
		String itemSn = jsonObject.optString("itemSn");
		String oldItemSn = jsonObject.optString("oldItemSn");
		// 物料数量
		String itemQty = jsonObject.optString("itemQty");

		String dataAuth = context.getUserPrincipal().getDataAuth();
		String userId = context.getUserPrincipal().getUserId();
		String deptId = context.getUserPrincipal().getDeptId();
		// 数据库事务
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		try {
			transactionStatus = transactionManager.getTransaction();
			// 校验当前输入的产品SN是否存在母本信息中
			List<QmInspectParentInfo> countMap = InspectionDao.getInspectParentInfo("", dataAuth, itemSn);
			if (countMap.size() > 0) {
//				return (T) Result.fail(ServiceFacade.getMessageSource().getProText("该产品编号已存在母本信息中,请重输", "default_module"));
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getProText("该产品编号已存在母本信息中,请重输", "default_module"));
			}
			List<Map<String, Object>> wmsMap = InspectionDao.getWmsStockInfoList(itemSn, dataAuth);
			if (wmsMap.size() > 0) {
//				return (T) Result.fail(ServiceFacade.getMessageSource().getProText("该产品编号已存在库存信息中,请重输", "default_module"));
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getProText("该产品编号已存在库存信息中,请重输", "default_module"));
			}
			List<Map<String, Object>> wmsOldMap = InspectionDao.getWmsStockInfoList(oldItemSn, dataAuth);
			// 获取到需要拆分的数据
			List<QmInspectParentInfo> lMap = InspectionDao.getInspectParentInfo(sId, dataAuth, "");
			// 获取当前登陆的用户数据
			QmInspectParentInfo infoMap = lMap.get(0);
			String itemCodeId = StrKit.toString(wmsOldMap.get(0).get("ITEM_CODE_ID"));
			String sQty = infoMap.getItemSn();

			BigDecimal itemQ = infoMap.getItemQty();
			// 对原数据进行 数量的删减
			InspectionDao.editInspectParentInfo(sId, sub(itemQ, itemQty), dataAuth);
			// 添加入库单物料SN详情表
			InspectionDao.addWmsReceiveDetail(sQty, itemSn, dataAuth, NumberKit.toBigDecimal(itemQty), userId,
					sub(itemQ, itemQty));
			// 添加物料数据进入库存物料中
			// 关联单号是否为复检单
			String status = "1";
			int count = InspectionDao.getRecheckByDocNo(sId);
			if (count > 0) {
				// 是,则物料状态为在库 不是,则物料状态为待入库
				status = "2";
				// 新增库存复检明细信息
				InspectionDao.insertRecheckDetail(itemSn, oldItemSn, itemQty, userId, dataAuth);
			}
			InspectionDao.addWmsStock(sQty, itemSn, dataAuth, NumberKit.toBigDecimal(itemQty), userId,
					sub(itemQ, itemQty), itemCodeId, status);

			String uId = IdKit.fastSimpleUUID();
			// 创建母本信息对象
			// 将查询到的数据进行转化成母本信息
			// 更改特定的数据
			infoMap.setId(uId);
			infoMap.setDataAuth(dataAuth);
			infoMap.setItemSn(itemSn);
			infoMap.setDeptId(deptId);
			infoMap.setCreateUser(userId);
			infoMap.setCreateTime(DateKit.currentTime());
			infoMap.setTestUser(userId);
			infoMap.setItemQty(new BigDecimal(itemQty));
			infoMap.setTestResult("1");
			infoMap.setHandle("1");
			infoMap.setErrorQty(new BigDecimal(0));
			InspectionDao.addInspectParentInfo(infoMap);
			InspectionDao.addItemSnInfo(dataAuth, oldItemSn, itemSn, itemQty, userId);
			// 事务提交
			transactionManager.commit(transactionStatus);
		} catch (Exception e) {
			// 事务回滚
			transactionManager.rollback(transactionStatus);
			e.printStackTrace();
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),e.getMessage());

		}
		return (T) Result.success(ServiceFacade.getMessageSource().getProText("拆分成功", "default_module"));
	}

	/**
	 * @Description 两个Double数相减
	 * 
	 * @param d1
	 * @param d2
	 * @return Double
	 */
	public static BigDecimal sub(BigDecimal d1, String d2) {
		BigDecimal b1 = new BigDecimal(d1 + "");
		;
		BigDecimal b2 = new BigDecimal(d2);
		return b1.subtract(b2);
	}
}

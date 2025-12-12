package moredev.mesinfo.productionplan.productiontasks.web.controller;

import com.more.fw.api.annotation.RepeatSubmit;
import com.more.fw.api.common.AppToolService;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.orm.TransactionSupport;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.pager.Pager;
import com.more.fw.api.pager.PagingResult;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.MapKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.common.barcode.GetSnService;
import moredev.mesinfo.productionplan.productiontasks.model.entity.PmProjectBase;
import moredev.mesinfo.productionplan.productiontasks.model.entity.PmProjectSn;
import moredev.mesinfo.productionplan.productiontasks.model.vo.CoBomDetailVo;
import moredev.mesinfo.productionplan.productiontasks.model.vo.PmProjectBaseVo;
import moredev.mesinfo.productionplan.productiontasks.service.ProjectBaseService;
import org.apache.commons.collections4.MapUtils;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import sync.SyncBase;

import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Description:工单信息接口
 * @version 1.0
 * @author hqj
 * @date 2022年12月5日 上午11:19:03 
 */
@RestController 
@RequestMapping("/webmvc/api/project/base")
public class ProjectBaseController {

	private static final Logger log = LoggerFactory.getLogger(ProjectBaseController.class);


	@Autowired
	private ProjectBaseService projectBaseService;

	/**
	 *
	 * @Description: 生成号段 
	 * @author hqj
	 * @date 2022年12月5日 上午11:45:38
	 * @return
	 */
	@PostMapping("/getSnRules")
	@ResponseBody
	public Result getSnRules() {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		String num = data.optString("num");
		String ruleId = data.optString("ruleId");
		String projectNo = data.optString("projectNo");
	    String params = "M_PARAM:'" + projectNo;
		Map<String, Object> rulelist = new GetSnService().getSnByConfigureId(ruleId, params, num, userPrincipal.getUserId(),
				userPrincipal.getDataAuth());
		String errMsg = rulelist.get("errmsg").toString();
		if (StrKit.isNotBlank(errMsg)) {
			return Result.fail(ResponseCode.BAD_REQUEST, errMsg);
		} else {
			List<String> rules = (List<String>) rulelist.get("list");
			return Result.success("success", rules);
		}
	}

	/**
	 *
	 * @Description: 加载产品Bom
	 * @author hqj
	 * @date 2022年12月5日 上午11:45:38
	 * @return
	 */
	@PostMapping("/getCoBomInfo")
	@ResponseBody
	public Result getCoBomInfo() {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		String modelCodeId = data.optString("modelCodeId");
		String productStep = data.optString("productStep");
		List<CoBomDetailVo> coBomInfoList = projectBaseService.getCoBomInfo(userPrincipal, modelCodeId, productStep);
		return Result.success("success", coBomInfoList);
	}

	/**
	 *
	 * @Description: 校验是否存在已审核的指示单
	 * @author hqj
	 * @date 2022年12月5日 上午11:45:38
	 * @return
	 */
	@PostMapping("/checkPrepareDoc")
	@ResponseBody
	public Object checkPrepareDoc() {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		// 工单Id
		String docId = data.optString("docId");
		String sql =  "SELECT COALESCE(NULLIF(T1.ID, ''), 'null') AS STATUS\r\n" +
				"  FROM T_PM_PROJECT_BASE T\r\n" +
				"  LEFT JOIN T_APS_PLAN_INFO T1\r\n" +
				"    ON T.ID = T1.PROJECT_ID\r\n" +
				"   AND T.DATA_AUTH = T1.DATA_AUTH\r\n" +
				"  WHERE 1 = 1   AND T.ID =  ? ";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		Map map = daoSupport.queryForMap(sql,docId);
		if (MapUtils.isNotEmpty(map)){
			return Result.fail("201","注：该工单已进行排产，请在排程界面下达");
		}
		//
		String modelCodeId = data.optString("modelCodeId");
		String res = projectBaseService.getCheckRes(modelCodeId, dataAuth);
		return Result.success("success", res);
	}

	/**
	 *
	 * @Description:获取工单基础信息
	 * @author hqj
	 * @date 2023年2月3日 下午4:19:52
	 * @return
	 */
	@PostMapping("/getProjectBaseInfo")
	@ResponseBody
	public Result getProjectBaseInfo() {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		// 工单Id
		String docId = data.optString("docId");
		PmProjectBaseVo pmProjectBaseVo = projectBaseService.getProjectBaseInfo(docId);
		return Result.success("success", pmProjectBaseVo);
	}

	/**
	 *
	 * @Description:工单关结
	 * @author hqj
	 * @date 2023年2月5日 下午11:23:40
	 * @return
	 */
	@PostMapping("/closeProject")
	@ResponseBody
	public Result closeProject() {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		TransactionSupport transactionSupport = ServiceFacade.getTransactionSupport();
		JdbcTransactionManager transactionManager = transactionSupport.getTransactionManager();
		JdbcTransactionStatus status = null;
		try {
			// 工单Id
			String docId = data.optString("docId");
			String memo = data.optString("memo");
			status = transactionManager.getTransaction();
			projectBaseService.validateDocInfoWithMoInfo(docId, dataAuth);
			projectBaseService.closeMonumberInfo(docId, dataAuth);
			projectBaseService.closeProject(docId, memo, userPrincipal);
			transactionManager.commit(status);
		} catch (Exception e) {
			transactionManager.rollback(status);
			return Result.fail(ResponseCode.BAD_REQUEST, e.getMessage());
		}
		return Result.success("success", null);
	}

	/**
	 *
	 * @Description: 工单下达
	 * @author hqj
	 * @date 2023年2月5日 下午11:23:26
	 * @return
	 */
	@PostMapping("/releaseProject")
	@RepeatSubmit
	@ResponseBody
	public Result releaseProject() {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		AppToolService appToolService = ServiceFacade.getAppToolService();
		TransactionSupport transactionSupport = ServiceFacade.getTransactionSupport();
		JdbcTransactionManager transactionManager = transactionSupport.getTransactionManager();
		JdbcTransactionStatus status = null;
		try {
			// 工单Id
			String docId = data.optString("docId");
			String controlType = data.optString("controlType");
			String productSide = data.optString("productSide");
			String productStep = data.optString("productStep");
			String linkQty = data.optString("linkQty");
			String paneQty = data.optString("paneQty");
			String areaId = data.optString("areaId");
			String prodDevice = data.optString("prodDevice");

			// 工单计划交货日期
			Date docPlanDeliveryDate = null; 
			if (0 != data.optLong("docPlanDeliveryDate")) {
				docPlanDeliveryDate = DateKit.date(data.optLong("docPlanDeliveryDate"));
			}
			// 工单预计开工日期
			Date docPlanStart = null;
			if (0 != data.optLong("docPlanStart")) {
				docPlanStart = DateKit.date(data.optLong("docPlanStart"));
			}
			// 工单预计完工时间
			Date docPlanEndTime = null;
			if (0 != data.optLong("docPlanEndTime")) {
				docPlanEndTime = DateKit.date(data.optLong("docPlanEndTime"));
			}
			// 工单销售单号
			String docSalesNo = data.optString("docSalesNo");

			Date planStart = null;
			if (0 != data.optLong("planStart")) {
				planStart = DateKit.date(data.optLong("planStart"));
			}
			Date planEndTime = null;
			if (0 != data.optLong("planEndTime")) {
				planEndTime = DateKit.date(data.optLong("planEndTime"));
			}
			BigDecimal planQty = new BigDecimal(data.optLong("planQty"));
			String memo = data.optString("momo");
			status = transactionManager.getTransaction();
			PmProjectBase pmProjectBase = projectBaseService.getProjectBase(docId);
			pmProjectBase.setProductStep(productStep);
			pmProjectBase.setProductSide(productSide);
			pmProjectBase.setPlanStart(planStart);
			pmProjectBase.setPlanEndTime(planEndTime);
			pmProjectBase.setAreaId(areaId);
			pmProjectBase.setMemo(memo);

			projectBaseService.validateDocInfoWithReleaseProject(pmProjectBase, dataAuth, data);
			BigDecimal checkPlanQty = projectBaseService.checkPlanQty(pmProjectBase, data.optInt("planQty"), "",
					productStep, productSide);

			pmProjectBase.setPlanQty(planQty);
			if ("4".equals(productSide)) {
				projectBaseService.addMoBase(pmProjectBase, "1", userPrincipal, controlType, paneQty, linkQty);
				projectBaseService.addMoBase(pmProjectBase, "2", userPrincipal, controlType, paneQty, linkQty);
			} else {
				projectBaseService.addMoBase(pmProjectBase, productSide, userPrincipal, controlType, paneQty, linkQty);
			}
			pmProjectBase = projectBaseService.getProjectBase(docId);
			appToolService.editSysDefCol(pmProjectBase, userPrincipal);
			String releaseStatus = "2";
			if (checkPlanQty.compareTo(BigDecimal.ZERO) == 0) {
				releaseStatus = "3";
//				pmProjectBase.setStatus("3");
//				pmProjectBase.setCloseEmp(userPrincipal.getUserId());
//				pmProjectBase.setCloseTime(DateKit.currentTime());
			}
			// 修改工单信息
			pmProjectBase.setReleaseStatus(releaseStatus); // 工单下达状态
			pmProjectBase.setPlanDeliveryDate(docPlanDeliveryDate); // 工单计划交货日期
			pmProjectBase.setPlanStart(docPlanStart); // 工单预计开工日期
			pmProjectBase.setPlanEndTime(docPlanEndTime); // 工单预计完工时间
			pmProjectBase.setSalesNo(docSalesNo); // 工单销售单号
			pmProjectBase.setProdDevice(prodDevice);
			projectBaseService.updateProject(pmProjectBase);

			//找半成品对应的成品code
			String bomSql = "SELECT t.* FROM T_CO_BOM t LEFT JOIN T_PM_PROJECT_BASE t2 on t2.model_code_id = t.id WHERE t2.id = ?";
			List<Map<String, Object>> bomList = ServiceFacade.getDaoSupport().queryForMapList(bomSql, new Object[] {docId});
			if (bomList !=null && bomList.size() > 0) {
				String itemCodeId = bomList.get(0).get("item_code_id").toString();
				String bomDetailSql = "SELECT t.*,t2.cb_item_code FROM T_CO_BOM_DETAIL t JOIN T_CO_BOM t2 ON t2.id = t.bom_id WHERE t.item_code_id = ? ";
				List<Map<String, Object>> bomDetailList = ServiceFacade.getDaoSupport().queryForMapList(bomDetailSql, new Object[] {itemCodeId});

				String cbItemCode = "";
				if (bomDetailList != null && bomDetailList.size() > 0 && bomDetailList.get(0) != null) {
					cbItemCode = bomDetailList.get(0).get("cb_item_code").toString();

					String baseSql = "UPDATE T_PM_MO_BASE SET cp_item_code = ? WHERE project_id = ?";
					ServiceFacade.getDaoSupport().executeSQL(baseSql, new Object[] {cbItemCode, docId});
				}
			}


			transactionManager.commit(status);
		} catch (Exception e) {
			transactionManager.rollback(status);
			log.error("[工单下达]：========================》"+ SyncBase.printError(e));
//			log.error(JSONUtils.valueToString(e));
			return Result.fail(ResponseCode.BAD_REQUEST, e.getMessage());
		}
		return Result.success("success", null);
	}

	/**
	 *
	 * @Description:获取下达最大数量
	 * @author hqj
	 * @date 2023年3月2日17:58:37
	 * @return
	 */
	@PostMapping("/getMaxPlanQty")
	@ResponseBody
	public Result getMaxPlanQty() {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		// 工单Id
		String docId = data.optString("docId");
		BigDecimal planQty = projectBaseService.getMaxPlanQty(docId);
		return Result.success("success", planQty);
	}

	@PostMapping("/getMaxPlanQtyByChange")
	@ResponseBody
	public Result getMaxPlanQtyByChange() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		// 工单Id
		String docId = data.optString("docId");
		String productStep = data.optString("productStep");
		String productSide = data.optString("productSide");
		BigDecimal planQty = projectBaseService.getMaxPlanQtyByChange(docId,productStep,productSide);
		return Result.success("success", planQty);
	}

	/**
	 * @author pjl
	 * @date 2023-7-10
	 * @Description 获取产品相关信息
	 * @return
	 */
	@PostMapping("/numberSegmentPrint")
	@ResponseBody
	public Response numberSegmentPrint() {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		//获取json参数
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		// 获得工单信息基础表id
		String Id = data.optString("id");
		Map<String, Object> res = null;
		try {
			res = projectBaseService.numberSegmentPrint(userPrincipal,Id);
		} catch (Exception e) {
			// TODO: handle exception
			return Result.fail(ResponseCode.SERVER_ERROR.getCode());
		}
		return Result.success("success",res);
	}

	/**
	 * @author pjl
	 * @date 2023-7-11
	 * @Description 初始化工单号段表信息
	 * @return
	 */
	@PostMapping("/initTableProjectListData")
	@ResponseBody
	public Response initTableProjectListData() {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		//获取json参数
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		String id = data.optString("id");
		JSONObject pagination = data.optJSONObject("pagination");
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		try {
			// 查询总条数
			String sqlString = "SELECT COUNT(T1.ID) AS TOTAL\r\n" +
					"FROM T_PM_PROJECT_SN T1\r\n" +
					"LEFT JOIN SY_USER T2\r\n" +
					"ON T1.PRINT_USER = T2.ID\r\n" +
					"LEFT JOIN SY_USER T3\r\n" +
					"ON T1.REPRINT_USER = T3.ID\r\n" +
					"WHERE PROJECT_ID = ? ";
			List<Map<String, Object>> maps = daoSupport.queryForMapList(sqlString,new Object[] {id});
			Object total = maps.get(0).get("TOTAL");
			pagination.put("total", total);

			String sql = "SELECT T1.ID,T1.PRO_SN,T1.PRINT_TIME,T1.DATA_AUTH ,T1.REPRINT_TIME,T2.NAME AS PRINT_USER,T3.NAME REPRINT_USER\r\n" +
					"FROM T_PM_PROJECT_SN T1\r\n" +
					"LEFT JOIN SY_USER T2\r\n" +
					"ON T1.PRINT_USER = T2.ID\r\n" +
					"LEFT JOIN SY_USER T3\r\n" +
					"ON T1.REPRINT_USER = T3.ID\r\n" +
					"WHERE PROJECT_ID = :id ";
			int page = pagination.optInt("page");
			int pageSize = pagination.optInt("pageSize");
			Pager pager = Pager.byPage(page, pageSize);
		    HashMap<String, Object> paramMap = MapKit.newHashMap();
		    paramMap.put("id", id);
		    PagingResult<PmProjectSn> returnList = daoSupport.pageForBeanList(sql, paramMap, pager, PmProjectSn.class);
//			List<PmProjectSn>  returnList= daoSupport.queryForBeanList(sql, new Object[] {id},PmProjectSn.class);
			return Result.success("success",returnList);
		} catch (Exception e) {
			// TODO: handle exception
			return Result.fail(ResponseCode.SERVER_ERROR.getCode());
		}
	}


	/**
	 * @author ljl
	 * @date 2025-07-30
	 * @Description 筛选生产部只能看到自己部门的工单
	 * @return
	 */
	@PostMapping("/orderSearch")
	@ResponseBody 
	public Response orderSearch() {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String deptId = userPrincipal.getDeptId();

		//部门
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String sql = "SELECT name FROM SY_DEPT WHERE ID = ?";
		Map<String, Object> deptList = daoSupport.queryForMap(sql, new Object[]{deptId});

		String deptName = deptList.get("name").toString();

		int strpos = deptName.indexOf("生产部-");
		String workshop_id = " ";

		int is_production = 1;
		//当前登录人是否属于生产，2属于生产，1不属于生产   
		if (strpos != -1) {
			log.info("2222222222222222222-------------");
			is_production = 2;
			String sql1 = "SELECT id FROM T_CO_AREA WHERE AREA_NAME = ?";
			Map<String, Object> workList = daoSupport.queryForMap(sql1, new Object[]{deptName});

			workshop_id = workList.get("id").toString();

		} else {
			log.info("11111111111-------------");
			is_production = 1;
			workshop_id = " ";
		}
		log.info("333333333333333-------------");

		Map<String, Object> resMap = new HashMap<String, Object>();
		resMap.put("deptName", deptName);
		resMap.put("is_production", is_production);
		resMap.put("workshop_id", workshop_id);

		return Result.success("success",resMap);
	}
}

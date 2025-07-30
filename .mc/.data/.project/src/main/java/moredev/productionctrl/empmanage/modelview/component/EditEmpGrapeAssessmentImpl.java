
package moredev.productionctrl.empmanage.modelview.component;

import com.more.buss.db.prduct.model.Ampeliograph;
import com.more.fw.api.buss.service.FuncService;

import org.bouncycastle.mime.MimeWriter;
import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ui.Model;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.productionctrl.empmanage.model.entity.EmpGrapeFormSub;
import moredev.productionctrl.empmanage.modelview.component.service.EmpGrapeService;
import oracle.security.o3logon.a;

import com.more.fw.api.security.UserPrincipal;

/**
 * @ClassName 员工考核
 * @Description: ...TODO
 * @version v1.0
 * @author lgh
 * @date 2022年11月24日上午10:26:45
 */
public class EditEmpGrapeAssessmentImpl implements FuncService {
	private static final Logger log = LoggerFactory.getLogger(EditEmpGrapeAssessmentImpl.class);
	/**
	 * 操作功能类源码
	 * 
	 * @context 业务模型相关请求上下文
	 * @return T
	 */
	EmpGrapeService empGrapeService = new EmpGrapeService();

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
		// 数据库事务

		try {

			// 考核数据
			JSONArray json = jsonObject.optJSONArray("grapeJson");
			// 当前时间 年月
			String thisDate = jsonObject.optString("yearMonth");
			// 员工id
			String empId = jsonObject.optString("empId");
			// 备注
			String memo = jsonObject.optString("memo");
			UserPrincipal userPrincipal = context.getUserPrincipal();
			SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
			List<Map<String, Object>> formId = empGrapeService.getEmpGrapeFormId(empId, thisDate);
			if (json.length() > 0) {
				for (int i = 0; i < json.length(); i++) {
					String uuid = IdKit.getSortedID();
					JSONObject job = json.getJSONObject(i);
					if (!job.isEmpty()) {
						if (!(job.get("SCORE").equals("null") || "".equals(job.get("SCORE")))) {
							String yearMonth = null;
							String dataString = job.get("checkDate").toString();
							yearMonth = thisDate + "-" + dataString;
							Date checkMonth = simpleDateFormat.parse(yearMonth);
							// 员工考核主表数据
							Ampeliograph ampeliograph = new Ampeliograph();
							ampeliograph.setId(uuid);
							ampeliograph.setDataAuth(userPrincipal.getDataAuth());
							ampeliograph.setDeptId(userPrincipal.getDeptId());
							ampeliograph.setCreateUser(userPrincipal.getUserId());
							ampeliograph.setCreateTime(DateKit.currentTime());
							ampeliograph.setCheckDate(checkMonth);
							ampeliograph.setMemo(memo);
							ampeliograph.setEmpId(empId);
							if (job.get("SCORE").equals("null") || "".equals(job.get("SCORE"))) {
								// ampeliograph.setTotalScore(null);
							} else {
								ampeliograph
										.setTotalScore(new BigDecimal(StrKit.toInt(job.get("SCORE").toString(), 0)));
							}
							// ampeliograph.setMemo(memo);
							if ( job.optString("MEMO", null)==null)  {

							} else {
								ampeliograph.setMemo(StrKit.toString(job.get("MEMO")));
							}
							if (i == 0) {
								if (formId != null) {
									for (int z = 0; z < formId.size(); z++) {
										empGrapeService.delEmpGroupSub(StrKit.toString(formId.get(z).get("ID")));
										empGrapeService.delEmpGroupForm(StrKit.toString(formId.get(z).get("ID")));
									}
								}
							}
							empGrapeService.saveEmpGrapeForm(ampeliograph);
							String subString = StrKit.toString(job.get("subList"));
							JSONArray subList = new JSONArray(subString);
							if (subList.length() > 0) {
								for (int z = 0; z < subList.length(); z++) {
									JSONObject objectSub = subList.getJSONObject(z);
									String subid = IdKit.getSortedID();
									EmpGrapeFormSub empGrapeFormSub = new EmpGrapeFormSub();
									empGrapeFormSub.setId(subid);
									empGrapeFormSub.setCreateTime(DateKit.currentTime());
									empGrapeFormSub.setCreateUser(userPrincipal.getUserId());
									empGrapeFormSub.setDataAuth(userPrincipal.getDataAuth());
									empGrapeFormSub.setDeptId(userPrincipal.getDeptId());
									empGrapeFormSub.setFormId(uuid);
									empGrapeFormSub.setItemName(StrKit.toString(objectSub.get("ITEM_NAME")));
									if (objectSub.get("SCORE").equals("null") || "".equals(objectSub.get("SCORE"))) {
										// empGrapeFormSub.setScore(null);
									} else {
										empGrapeFormSub.setScore(
												new BigDecimal(StrKit.toInt(objectSub.get("SCORE").toString(), 0)));
									}
									if (objectSub.optString("MEMO", null)==null) {
										// empGrapeFormSub.setMemo(null);
									} else {
										empGrapeFormSub.setMemo(StrKit.toString(objectSub.get("MEMO")));
									}
									empGrapeService.saveEmpGrapeSub(empGrapeFormSub);
								}

							}
						}
					}
				}
			}
			// 事务提交
		} catch (Exception e) {
			// TODO: handle exception
			// 事务回滚
		  log.error("{}",e);
			return (T) Result.fail(
					ServiceFacade.getMessageSource().getProText("保存葡萄图员工失败", "default_module") + ":" + e.getMessage());
		}
		return (T) Result.success(ServiceFacade.getMessageSource().getProText("保存成功", "default_module"));
	}
}

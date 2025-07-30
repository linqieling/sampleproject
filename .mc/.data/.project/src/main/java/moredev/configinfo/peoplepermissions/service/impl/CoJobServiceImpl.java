package moredev.configinfo.peoplepermissions.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.github.houbb.heaven.util.id.impl.Ids;
import com.more.buss.db.typeofwork.CoJob;
import com.more.buss.db.typeofwork.CoJobCmdlist;
import com.more.buss.db.typeofwork.CoUserJob;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.job.BussJob;
import com.more.mes.util.resolve.MapKeyToUpperCase;
import com.sun.tools.classfile.Opcode.Set;

import moredev.common.cls.command.HumpTurnUtil;
import moredev.common.cls.command.MultilingualUtil;
import moredev.configinfo.peoplepermissions.dao.CoJobDao;
import moredev.configinfo.peoplepermissions.service.CoJobService;

@Service
public class CoJobServiceImpl implements CoJobService {

	@Autowired
	private CoJobDao coJobDao;

	/**
	 * 判断工种名称是否唯一
	 */
	@Override
	public int getExistByJobName(String jobName, String dataAuth, String id) {
		// TODO Auto-generated method stub
		int count = coJobDao.getExistByJobName(jobName, dataAuth, id);
		return count;
	}

	@Override
	public Response getCoJobInfoList(Map<String, Object> map) {
		// TODO Auto-generated method stub
		Map<String, Object> map2 = new HashMap<String, Object>();
		try {
			String jobId = StrKit.toString(map.get("jobId"));
			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
			List<Map<String, Object>> leftDataList = coJobDao.getNoSelectCoJob(jobId, userPrincipal.getDeptId());
			List<Map<String, Object>> rigthDataList = coJobDao.getSelectCoJob(jobId, userPrincipal.getDeptId());
			map2.put("leftDataList", MapKeyToUpperCase.upperCaseMapList(leftDataList));
			map2.put("rightDataList", MapKeyToUpperCase.upperCaseMapList(rigthDataList));
			return Result.success(map2);
		} catch (Exception e) {
			throw new ExtApiException(ResponseCode.SERVER_ERROR.getCode(), MultilingualUtil.handleLanguage("发生异常"));
		}

	}

	/**
	 * 添加 工种配置
	 */
	@Override
	public Response addCoJobInfo(Map<String, Object> map) {
		// TODO Auto-generated method stub
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		try {
			transactionStatus = transactionManager.getTransaction();
			String jobId = StrKit.toString(map.get("jobId"));
			CoJob coJob = coJobDao.getCoJobById(jobId);
			String[] userIds = StrKit.toString(map.get("userId")).split(",");
			if (coJob != null) {
				if (StrKit.isNotBlank(userIds.toString())) {
					for (int i = 0; i < userIds.length; i++) {
						CoUserJob coUserjob = new CoUserJob();
						coUserjob.setId(IdKit.getSortedID());
						coUserjob.setDataAuth(coJob.getDataAuth());
						coUserjob.setCreateTime(DateKit.currentTime());
						coUserjob.setCreateUser(userPrincipal.getUserId());
						coUserjob.setDeptId(coUserjob.getDeptId());
						coUserjob.setUserId(userIds[i]);
						coUserjob.setJobId(jobId);
						coJobDao.addCoJobInfo(coUserjob);
					}
				}
			}

			transactionManager.commit(transactionStatus);
		} catch (Exception e) {
			// TODO: handle exception
			transactionManager.rollback(transactionStatus);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), MultilingualUtil.handleLanguage("添加失败"));
		} catch (Throwable e) {
			transactionManager.rollback(transactionStatus);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), MultilingualUtil.handleLanguage("添加失败"));
		}
		return Result.success(MultilingualUtil.handleLanguage("添加成功"));
	}

	@Override
	public Response deleteCoJobInfo(Map<String, Object> map) {
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		try {
			transactionStatus = transactionManager.getTransaction();
			String jobId = StrKit.toString(map.get("jobId"));
			String[] userId = StrKit.toString(map.get("userId")).split(",");
			for (int i = 0; i < userId.length; i++) {
				CoUserJob coUserjob = new CoUserJob();
				coUserjob.setUserId(userId[i]);
				coUserjob.setJobId(jobId);
				coJobDao.deleteCoJobInfo(coUserjob);
			}
			transactionManager.commit(transactionStatus);
		} catch (Exception e) {
			// TODO: handle exception
			transactionManager.rollback(transactionStatus);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), MultilingualUtil.handleLanguage("移除失败"));
		} catch (Throwable e) {
			transactionManager.rollback(transactionStatus);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), MultilingualUtil.handleLanguage("移除失败"));
		}
		return Result.success(MultilingualUtil.handleLanguage("移除成功"));
	}

	@Override
	public Response getNotInstructionSetTree(Map<String, Object> map) {
		// TODO Auto-generated method stub
		String jobId = StrKit.toString(map.get("jobId"));
		String dataAuth = StrKit.toString(map.get("dataAuth"));
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		List<Map<String, Object>> oneInstrucJobTreeWisForm = coJobDao.getOneInstrucJobTreeWisForm(jobId, dataAuth,
				userPrincipal.getUserId());
		List<Map<String, Object>> result = this.resolveJobListWisform(oneInstrucJobTreeWisForm, jobId, dataAuth);
		return Result.success(result);
	}

	private List<Map<String, Object>> resolveJobListWisform(List<Map<String, Object>> selectInstrucJobList,
			String jobId, String dataAuth) {
		List<Map<String, Object>> result2 = new ArrayList<Map<String, Object>>();
		if (selectInstrucJobList.size() > 0) {

			Map<String, Object> oneMap = new HashMap<String, Object>();
			oneMap.put("key", "-1");
			oneMap.put("id", "-1");
			oneMap.put("parent", "-1");
			oneMap.put("title", "全部");
			oneMap.put("value", "-1");
			oneMap.put("flag", "1");
			oneMap.put("extValue", new HashMap());
			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
			List<Map<String, Object>> twoList = new ArrayList<Map<String, Object>>();
			for (int i = 0; i < selectInstrucJobList.size(); i++) {
				String tcsCode = StrKit.toString(selectInstrucJobList.get(i).get("TCS_CODE_ONE"));
				String tcsName = StrKit.toString(selectInstrucJobList.get(i).get("TCS_NAME_ONE"));
				List<Map<String, Object>> threeList = new ArrayList<Map<String, Object>>();
				List<Map<String, Object>> list = coJobDao.getOneInstrucJobTreeChildrenWisForm(jobId, dataAuth, tcsCode,
						userPrincipal.getUserId());
				Map<String, Object> twoMap = new HashMap<String, Object>();
				Map<String, Object> extValueMap = new HashMap<String, Object>();
				extValueMap.put("falg", "2");
				twoMap.put("key", tcsCode);
				twoMap.put("id", tcsCode);
				twoMap.put("parent", -1);
				twoMap.put("title", tcsName);
				twoMap.put("value", tcsCode);
				twoMap.put("flag", "2");
				twoMap.put("extValue", extValueMap);
				for (int j = 0; j < list.size(); j++) {
					Map<String, Object> threeMap = new HashMap<String, Object>();
					Map<String, Object> extValueMap1 = new HashMap<String, Object>();
					extValueMap1.put("falg", "3");
					String trlCodeChrilden = StrKit.toString(list.get(j).get("TCL_CODE"));
					String trsCodeChrilden = StrKit.toString(list.get(j).get("TCS_CODE"));
					String tclNameChrilden = StrKit.toString(list.get(j).get("TCL_NAME"));
					threeMap.put("key", trsCodeChrilden + "-" + trlCodeChrilden);
					threeMap.put("id", trsCodeChrilden + "-" + trlCodeChrilden);
					threeMap.put("parent", trsCodeChrilden);
					threeMap.put("title", tclNameChrilden);
					threeMap.put("value", trsCodeChrilden + "-" + trlCodeChrilden);
					threeMap.put("extValue", extValueMap1);
					threeMap.put("children", null);
					threeList.add(threeMap);
				}
				twoMap.put("children", threeList);
				twoList.add(twoMap);
			}
			oneMap.put("children", twoList);
			result2.add(oneMap);
		}
		return result2;
	}

	@Override
	public Response getInstructionSetSelectTree(Map<String, Object> map) {
		// TODO Auto-generated method stub
		String jobId = StrKit.toString(map.get("jobId"));
		String dataAuth = StrKit.toString(map.get("dataAuth"));
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		List<Map<String, Object>> oneInstrucJobTreeWisForm = coJobDao.getOneInstrucJobSelectTreeWisForm(jobId, dataAuth,
				userPrincipal.getUserId());
		List<Map<String, Object>> result = this.resolveJobListSelectWisform(oneInstrucJobTreeWisForm, jobId, dataAuth);
		return Result.success(result);
	}

	private List<Map<String, Object>> resolveJobListSelectWisform(List<Map<String, Object>> oneInstrucJobTreeWisForm,
			String jobId, String dataAuth) {
		List<Map<String, Object>> result2 = new ArrayList<Map<String, Object>>();
		if (oneInstrucJobTreeWisForm.size() > 0) {
			Map<String, Object> oneMap = new HashMap<String, Object>();
			oneMap.put("key", "-1");
			oneMap.put("id", "-1");
			oneMap.put("parent", "-1");
			oneMap.put("title", "全部");
			oneMap.put("value", "-1");
			oneMap.put("flag", "1");
			oneMap.put("extValue", new HashMap());
			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
			List<Map<String, Object>> twoList = new ArrayList<Map<String, Object>>();
			for (int i = 0; i < oneInstrucJobTreeWisForm.size(); i++) {
				String tcsCode = StrKit.toString(oneInstrucJobTreeWisForm.get(i).get("TCS_CODE_ONE"));
				String tcsName = StrKit.toString(oneInstrucJobTreeWisForm.get(i).get("TCS_NAME_ONE"));
				List<Map<String, Object>> threeList = new ArrayList<Map<String, Object>>();
				List<Map<String, Object>> list = coJobDao.getOneInstrucJobSelectTreeChildrenWisForm(jobId, dataAuth,
						tcsCode, userPrincipal.getUserId());
				Map<String, Object> twoMap = new HashMap<String, Object>();
				Map<String, Object> extValueMap = new HashMap<String, Object>();
				extValueMap.put("falg", "2");
				twoMap.put("key", tcsCode);
				twoMap.put("id", tcsCode);
				twoMap.put("parent", -1);
				twoMap.put("title", tcsName);
				twoMap.put("value", tcsCode);
				twoMap.put("extValue", extValueMap);
				for (int j = 0; j < list.size(); j++) {
					Map<String, Object> threeMap = new HashMap<String, Object>();
					Map<String, Object> extValueMap1 = new HashMap<String, Object>();
					extValueMap1.put("falg", "3");
					String trlCodeChrilden = StrKit.toString(list.get(j).get("TCL_CODE"));
					String trsCodeChrilden = StrKit.toString(list.get(j).get("TCS_CODE"));
					String tclNameChrilden = StrKit.toString(list.get(j).get("TCL_NAME"));
					threeMap.put("key", trsCodeChrilden + "-" + trlCodeChrilden);
					threeMap.put("id", trsCodeChrilden + "-" + trlCodeChrilden);
					threeMap.put("parent", trsCodeChrilden);
					threeMap.put("title", tclNameChrilden);
					threeMap.put("value", trsCodeChrilden + "-" + trlCodeChrilden);
					threeMap.put("extValue", extValueMap1);
					threeList.add(threeMap);
				}
				twoMap.put("children", threeList);
				twoList.add(twoMap);
			}
			oneMap.put("children", twoList);
			result2.add(oneMap);
		}

		return result2;
	}

	@Override
	public Response getCoJobInfoListCount(Map<String, Object> map) {
		Map<String, Object> map2 = new HashMap<String, Object>();
		try {
			String jobId = StrKit.toString(map.get("jobId"));
			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
			int noSelectCount = coJobDao.getNoSelectCoJobCount(jobId, userPrincipal.getDeptId());
			int selectCount = coJobDao.getSelectCoJobCount(jobId, userPrincipal.getDeptId());
			map2.put("noSelectCount", noSelectCount);
			map2.put("selectCount", selectCount);
			return Result.success(map2);
		} catch (Exception e) {
			throw new ExtApiException(ResponseCode.SERVER_ERROR.getCode(), MultilingualUtil.handleLanguage("发生异常"));
		}
	}

	@Override
	public Response addConfigurePowerTree(Map<String, Object> map) {
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		try {
			transactionStatus = transactionManager.getTransaction();
			String jobId = StrKit.toString(map.get("jobId"));
			String[] keyData = StrKit.toString(map.get("keyData")).split(",");
			CoJob coJob = coJobDao.getCoJobById(jobId);
			if (coJob != null) {
				for (int i = 0; i < keyData.length; i++) {
					String[] crsAndCrl = keyData[i].split("-");
					CoJobCmdlist coJobCmdlist = new CoJobCmdlist();
					coJobCmdlist.setId(IdKit.getSortedID());
					coJobCmdlist.setDataAuth(coJob.getDataAuth());
					coJobCmdlist.setDeptId(coJob.getDeptId());
					coJobCmdlist.setCreateTime(DateKit.currentTime());
					coJobCmdlist.setCreateUser(userPrincipal.getUserId());
					coJobCmdlist.setCmjTcsCode(crsAndCrl[0]);
					coJobCmdlist.setCmjTclCode(crsAndCrl[1]);
					coJobCmdlist.setJobId(jobId);
					coJobDao.addCoJobCmdList(coJobCmdlist);
				}
			}
			transactionManager.commit(transactionStatus);
		} catch (Exception e) {
			// TODO: handle exception
			transactionManager.rollback(transactionStatus);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), MultilingualUtil.handleLanguage("添加失败"));
		} catch (Throwable e) {
			transactionManager.rollback(transactionStatus);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), MultilingualUtil.handleLanguage("添加失败"));
		}
		return Result.success(MultilingualUtil.handleLanguage("添加成功"));
	}

	@Override
	public Response deleteConfigurePowerTree(Map<String, Object> map) {
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		try {
			transactionStatus = transactionManager.getTransaction();
			String jobId = StrKit.toString(map.get("jobId"));
			String[] keyData = StrKit.toString(map.get("keyData")).split(",");
			for (int i = 0; i < keyData.length; i++) {
				String[] crsAndCrl = keyData[i].split("-");
				CoJobCmdlist coJobCmdlist = new CoJobCmdlist();
				coJobCmdlist.setCmjTcsCode(crsAndCrl[0]);
				coJobCmdlist.setCmjTclCode(crsAndCrl[1]);
				coJobCmdlist.setJobId(jobId);
				coJobDao.deleteCoJobCmdList(coJobCmdlist);
			}
			transactionManager.commit(transactionStatus);
		} catch (Exception e) {
			// TODO: handle exception
			transactionManager.rollback(transactionStatus);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), MultilingualUtil.handleLanguage("移除失败"));
		} catch (Throwable e) {
			transactionManager.rollback(transactionStatus);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), MultilingualUtil.handleLanguage("移除失败"));
		}
		return Result.success(MultilingualUtil.handleLanguage("移除成功"));
	}

	@Override
	public Response getInstructionSetTreeCount(Map<String, Object> map) {
		// TODO Auto-generated method stub
		HashMap<String, Object> map2 = new HashMap<String, Object>();
		try {
			String jobId = StrKit.toString(map.get("jobId"));
			String dataAuth = StrKit.toString(map.get("dataAuth"));
			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
			int noSelectCount = coJobDao.getNoSelectCoJobListTreeCount(jobId, dataAuth);
			int selectCount = coJobDao.getSelectCoJobListTreeCount(jobId, dataAuth);
			map2.put("noSelectCount", noSelectCount);
			map2.put("selectCount", selectCount);
			return Result.success(map2);
		} catch (Exception e) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), MultilingualUtil.handleLanguage("查询失败"));
		}
	}

}

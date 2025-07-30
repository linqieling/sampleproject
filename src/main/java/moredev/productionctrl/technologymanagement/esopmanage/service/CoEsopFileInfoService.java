package moredev.productionctrl.technologymanagement.esopmanage.service;

import java.util.Date;
import java.util.List;
import java.util.Map;

import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.productionctrl.technologymanagement.esopmanage.dao.CoEsopFileInfoDao;
import moredev.productionctrl.technologymanagement.esopmanage.model.entity.CoEsopFileInfo;
import moredev.productionctrl.technologymanagement.esopmanage.model.entity.CoEsopFileModelInfoSub;
import moredev.productionctrl.technologymanagement.esopmanage.model.entity.CoEsopInfo;
import moredev.productionctrl.technologymanagement.esopmanage.model.entity.CoEsopInfoLog;
import moredev.productionctrl.technologymanagement.esopmanage.model.entity.CoEsopModelInfo;

/**
 * @ClassName esop文件信息业务层
 * @Description: ...TODO
 * @version v1.0
 * @author lgh
 * @date 2023年1月29日
 */
public class CoEsopFileInfoService {

	CoEsopFileInfoDao coEsopFileInfoDao = new CoEsopFileInfoDao();

	/**
	 * @Description: 文件编码唯一性
	 * @param fileCode
	 * @param dataAuth
	 * @return
	 * @return int
	 * @version v1.0
	 * @author lgh
	 * @date 2023年1月29日
	 */

	public int onlyFileCode(String fileCode, String dataAuth, String id) {
		// TODO Auto-generated method stub
		int count = coEsopFileInfoDao.onlyFileCode(fileCode, dataAuth, id);

		return count;
	}

	/**
	 * @Description:校验版本唯一性
	 * @param fileName
	 * @param fileVer
	 * @param dataAuth
	 * @return
	 * @return int
	 * @version v1.0
	 * @author lgh
	 * @date 2023年1月29日
	 */
	public int onlyfileVer(String fileName, String fileVer, String dataAuth, String id) {
		// TODO Auto-generated method stub
		int count = coEsopFileInfoDao.onlyfileVer(fileName, fileVer, dataAuth, id);
		return count;
	}

	public CoEsopFileInfo getCoEsopFileInfoList(String id) {
		// TODO Auto-generated method stub
		CoEsopFileInfo coEsopFileInfo = coEsopFileInfoDao.getCoEsopFileInfoList(id);
		return coEsopFileInfo;
	}

	public CoEsopInfo getCoEsopInfoList(String id) {
		// TODO Auto-generated method stub
		CoEsopInfo coEsopInfo = coEsopFileInfoDao.getCoEsopInfoList(id);
		return coEsopInfo;
	}

	public CoEsopModelInfo getCoEsopModelInfo(String id) {
		// TODO Auto-generated method stub
		CoEsopModelInfo coEsopModelInfo = coEsopFileInfoDao.getCoEsopModelInfo(id);
		return coEsopModelInfo;
	}

	public CoEsopFileInfo getCoEsopFileInfoByFileName(String fileName, String fileVer, String dataAuth) {
		// TODO Auto-generated method stub
		CoEsopFileInfo coEsopFileInfo = coEsopFileInfoDao.getCoEsopFileInfoByFileName(fileName, fileVer, dataAuth);
		return coEsopFileInfo;
	}

	public void updateCoEsopFileInfoStatus(String id, String status) {
		// TODO Auto-generated method stub
		// 数据库事务
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		try {
			transactionStatus = transactionManager.getTransaction();
			CoEsopFileInfo coEsopFileInfoList = coEsopFileInfoDao.getCoEsopFileInfoList(id);
			coEsopFileInfoList.setStatus(id);
			coEsopFileInfoList.setStatus(status);
			ServiceFacade.getDaoSupport().update(coEsopFileInfoList);
			transactionManager.commit(transactionStatus);
		} catch (Exception e) {
			// TODO: handle exception
			// 事务回滚
			transactionManager.rollback(transactionStatus);
			// TODO: handle exception
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("审核失败", "default_module"));
		}
	}

	/**
	 * @Description: 新增信息表
	 * @param coEsopInfo
	 * @param userPrincipal
	 * @return void
	 * @version v1.0
	 * @author lgh
	 * @date 2023年2月3日
	 */
	public void addCoEsopInfo(CoEsopInfo coEsopInfo, UserPrincipal userPrincipal) {
		coEsopInfo.setCreateTime(DateKit.currentTime());
		coEsopInfo.setCreateUser(userPrincipal.getUserId());
		coEsopInfo.setDeptId(userPrincipal.getDeptId());
		coEsopInfo.setDataAuth(userPrincipal.getDataAuth());
		ServiceFacade.getDaoSupport().insertOrUpdate(coEsopInfo);
		// TODO Auto-generated method stub

	}

	/**
	 * @Description: 新增文件信息表
	 * @param coEsopInfo
	 * @param userPrincipal
	 * @return void
	 * @version v1.0
	 * @author lgh
	 * @date 2023年2月3日
	 */
	public void addCoEsopFileInfo(CoEsopFileInfo coEsopFileInfo, UserPrincipal userPrincipal) {
		coEsopFileInfo.setCreateTime(DateKit.currentTime());
		coEsopFileInfo.setCreateUser(userPrincipal.getUserId());
		coEsopFileInfo.setDeptId(userPrincipal.getDeptId());
		coEsopFileInfo.setDataAuth(userPrincipal.getDataAuth());
		ServiceFacade.getDaoSupport().insert(coEsopFileInfo);
		// TODO Auto-generated method stub

	}

	/**
	 * @Description: TODO 新增文件产品关系表
	 * @param coEsopFileModelInfoSub
	 * @param userPrincipal
	 * @return void
	 * @version v1.0
	 * @author lgh
	 * @date 2023年2月3日
	 */
	public void addCoEsopFileModelInfoSub(CoEsopFileModelInfoSub coEsopFileModelInfoSub, UserPrincipal userPrincipal) {
		// TODO Auto-generated method stub
		coEsopFileModelInfoSub.setCreateTime(DateKit.currentTime());
		coEsopFileModelInfoSub.setCreateUser(userPrincipal.getUserId());
		coEsopFileModelInfoSub.setDeptId(userPrincipal.getDeptId());
		coEsopFileModelInfoSub.setDataAuth(userPrincipal.getDataAuth());
		ServiceFacade.getDaoSupport().insert(coEsopFileModelInfoSub);
	}

	/**
	 * @Description: TODO 新增产品表
	 * @param coEsopModelInfo
	 * @param userPrincipal
	 * @return void
	 * @version v1.0
	 * @author lgh
	 * @date 2023年2月3日
	 */
	public void addCoEsopModelInfo(CoEsopModelInfo coEsopModelInfo, UserPrincipal userPrincipal) {
		// TODO Auto-generated method stub
		coEsopModelInfo.setCreateTime(DateKit.currentTime());
		coEsopModelInfo.setCreateUser(userPrincipal.getUserId());
		coEsopModelInfo.setDeptId(userPrincipal.getDeptId());
		coEsopModelInfo.setDataAuth(userPrincipal.getDataAuth());
		ServiceFacade.getDaoSupport().insertOrUpdate(coEsopModelInfo);
	}

	/**
	 * @Description: TODO 新增日志表
	 * @param coEsopModelInfo
	 * @param userPrincipal
	 * @return void
	 * @version v1.0
	 * @author lgh
	 * @date 2023年2月3日
	 */
	public void addCoEsopInfoLog(CoEsopInfoLog coEsopInfoLog, UserPrincipal userPrincipal) {
		// TODO Auto-generated method stub
		coEsopInfoLog.setCreateTime(DateKit.currentTime());
		coEsopInfoLog.setCreateUser(userPrincipal.getUserId());
		coEsopInfoLog.setDeptId(userPrincipal.getDeptId());
		coEsopInfoLog.setDataAuth(userPrincipal.getDataAuth());
		ServiceFacade.getDaoSupport().insert(coEsopInfoLog);
	}

	/**
	 * @Description: 根据fileId 查找PM_ESOP文件信息表
	 * @param fileId
	 * @return
	 * @return CoEsopFileInfo
	 * @version v1.0
	 * @author lgh
	 * @date 2023年2月17日
	 */
	public CoEsopFileInfo getCoEsopFileInfoById(String fileId) {
		// TODO Auto-generated method stub
		CoEsopFileInfo find = ServiceFacade.getDaoSupport().find(fileId, CoEsopFileInfo.class);
		return find;
	}

	/**
	 * @Description: 判断文件信息表 是否在相同的文件编码
	 * @param fileId
	 * @param dataAuth
	 * @param fileVer
	 * @return
	 * @return int
	 * @version v1.0
	 * @author lgh
	 * @date 2023年2月17日
	 */
	public int getIsNotExistsCoEsopInfo(String fileId, String dataAuth, String fileVer, String id) {
		// TODO Auto-generated method stub
		int count = coEsopFileInfoDao.getIsNotExistsCoEsopInfo(fileId, dataAuth, fileVer, id);
		return count;
	}

	/**
	 * @Description: TODO 判断文件产品表下是否存在 默认 和有效都是Y的情况
	 * @param modelCodeId
	 * @param userPrincipal
	 * @param isValid
	 * @param isDetault
	 * @return
	 * @return int
	 * @version v1.0
	 * @author lgh
	 * @date 2023年2月17日
	 */
	public int existCoEsopModelInfo(String modelCodeId, UserPrincipal userPrincipal, String isValid, String isDetault,
			String productStep, String productSide, String groupId, String id) {
		// TODO Auto-generated method stub

		int count = coEsopFileInfoDao.existCoEsopModelInfo(modelCodeId, userPrincipal.getDataAuth(), isValid, isDetault,
				productStep, productSide, groupId, id);
		return count;
	}

	/**
	 * @Description: 通过文件ID 去查找关联关系表对象
	 * @param id 文件id
	 * @return
	 * @return CoEsopFileModelInfoSub
	 * @version v1.0
	 * @author lgh
	 * @date 2023年2月17日
	 */
	public List<CoEsopFileModelInfoSub> getCoEsopFileModelInfoSubByCoEsopInfoId(String fileId, String dataAuth) {
		// TODO Auto-generated method stub
		List<CoEsopFileModelInfoSub> coEsopFileModelInfoSub = coEsopFileInfoDao
				.getCoEsopFileModelInfoSubByCoEsopInfoId(fileId, dataAuth);
		return coEsopFileModelInfoSub;
	}

	/**
	 * @Description: 通过产品ID 查找
	 * @param id
	 * @param dataAuth
	 * @return
	 * @return List<CoEsopFileModelInfoSub>
	 * @version v1.0
	 * @author lgh
	 * @date 2023年2月23日
	 */
	public List<CoEsopFileModelInfoSub> getCoEsopFileModelInfoSubByCoEsopInfoModelId(String id, String dataAuth) {
		// TODO Auto-generated method stub
		List<CoEsopFileModelInfoSub> coEsopFileModelInfoSub = coEsopFileInfoDao
				.getCoEsopFileModelInfoSubByCoEsopInfoModelId(id, dataAuth);
		return coEsopFileModelInfoSub;
	}

	public void delCoEsopModelInfo(CoEsopModelInfo coEsopModelInfo) {
		// TODO Auto-generated method stub
		ServiceFacade.getDaoSupport().delete(coEsopModelInfo);
	}

	public void editCoEsopFileInfo(CoEsopFileInfo coEsopFileInfo) {
		// TODO Auto-generated method stub
		ServiceFacade.getDaoSupport().update(coEsopFileInfo);
	}

	public CoEsopModelInfo getCoEsopModelInfoById(String esopModelId) {
		// TODO Auto-generated method stub
		CoEsopModelInfo coEsopModelInfo = ServiceFacade.getDaoSupport().find(esopModelId, CoEsopModelInfo.class);
		return coEsopModelInfo;
	}

	public List<Map<String, Object>> getCoEsopModelAndBomAndItemInfoById(String esopModelId, String esopInfoId) {
		// TODO Auto-generated method stub
		List<Map<String, Object>> list = coEsopFileInfoDao.getCoEsopModelAndBomAndItemInfoById(esopModelId, esopInfoId);
		return list;
	}

	public List<Map<String, Object>> getCoEsopModelInfoById(String modelCodeId, String dataAuth) {
		List<Map<String, Object>> list = coEsopFileInfoDao.getCoEsopModelInfoList(modelCodeId, dataAuth);
		return list;
	}

	/**
	 * @Description: 通过ID删除关系表数据
	 * @param id
	 * @return void
	 * @version v1.0
	 * @author lgh
	 * @date 2023年2月20日
	 */
	public void delCoEsopFileModelInfoSubByFileId(CoEsopFileModelInfoSub coEsopFileModelInfoSub) {
		// TODO Auto-generated method stub
		coEsopFileInfoDao.delCoEsopFileModelInfoSubByFileId(coEsopFileModelInfoSub);
	}

	/**
	 * @Description: TODO methods
	 * @param modelCodeId
	 * @param dataAuth
	 * @return
	 * @return int
	 * @version v1.0
	 * @author lgh
	 * @date 2023年2月22日
	 */
	public int isExistModoelCodeId(String modelCodeId, String dataAuth, String id) {
		// TODO Auto-generated method stub
		int count = coEsopFileInfoDao.isExistModoelCodeId(modelCodeId, dataAuth, id);
		return count;
	}

	public void delCoEsopInfo(CoEsopInfo coEsopInfo) {
		// TODO Auto-generated method stub
		ServiceFacade.getDaoSupport().delete(coEsopInfo);
	}

	public List<Map<String, Object>> getByCoEsopInfoId(String esopFileId) {
		// TODO Auto-generated method stub
		List<Map<String, Object>> list = coEsopFileInfoDao.getByCoEsopInfoId(esopFileId);
		return list;
	}

	/**
	 * @Description: 文件信息审核成功
	 * @param map
	 * @return
	 * @return Response
	 * @version v1.0
	 * @author lgh
	 * @date 2023年3月27日
	 */
	public Response editAuditCoEsopFileInfo(Map<String, Object> map) {
		// TODO Auto-generated method stub
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		try {
			transactionStatus = transactionManager.getTransaction();
			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
			String id = StrKit.toString(map.get("id"));
			String status = StrKit.toString(map.get("status"));
			CoEsopFileInfo coEsopFileInfo = new CoEsopFileInfo();
			coEsopFileInfo.setId(id);
			coEsopFileInfo.setStatus(status);
			coEsopFileInfo.setAuditUser(userPrincipal.getUserId());
			coEsopFileInfo.setAuditTime(new Date());
			coEsopFileInfoDao.updateCoEsopFileInfoById(coEsopFileInfo);
			transactionManager.commit(transactionStatus);
		} catch (Exception e) {
			transactionManager.rollback(transactionStatus);
			return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("操作失败", "default_module"));
		}
		return Result.success(ServiceFacade.getMessageSource().getProText("操作成功", "default_module"));
	}

	public int isExistEsopInfo(String modelCodeId, String dataAuth, String productStep, String productSide,
			String groupId, String id) {
		// TODO Auto-generated method stub
		int count = coEsopFileInfoDao.isExistEsopInfo(modelCodeId, dataAuth, productStep, productSide, groupId, id);
		return count;
	}

	public CoEsopModelInfo getCoEsopModelInfo(String modelCodeId, String dataAuth, String productStep,
			String productSide, String groupId) {
		// TODO Auto-generated method stub
		CoEsopModelInfo esopModelInfo = coEsopFileInfoDao.getCoEsopModelInfo(modelCodeId, dataAuth, productStep,
				productSide, groupId);
		return esopModelInfo;
	}

	public void updateIsDefaultFlag(String esopModelId) {
		coEsopFileInfoDao.updateIsDefaultFlag(esopModelId);
	}
	public CoEsopInfo getCoEsopInfo(String fileId) {
		return coEsopFileInfoDao.getCoEsopInfo(fileId);
	}

}

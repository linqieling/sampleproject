package com.more.mes.common.utils.file;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.apache.commons.fileupload.FileItem;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.storage.StorageService;
import com.more.fw.api.storage.exception.StorageException;
import com.more.fw.common.tools.FilePathKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.label.dto.FileModelDto;
import com.more.mes.common.utils.constants.MCConstants;

public class McFileHelper {
	private static final DaoSupport daoSupport = ServiceFacade.getDaoSupport();
	private static final Log log = LogFactory.getLog(McFileHelper.class);
	private static final StorageService storageService = ServiceFacade.getStorageService();

	/**
	 * @title 通过modelAction上传文件
	 * @param modelAction
	 * @param relativePath 保存文件的相对路径 格式：/pro
	 * @description 通过modelAction上传文件
	 * @author yuqian
	 * @updateTime 2022/5/11
	 * @return List<FileModel>
	 * @changelog
	 */
	public static List<FileModelDto> uploadFiles(String relativePath, String formId, Map<String, List<FileItem>> upfiles) {
		try {
			List<FileModelDto> mFileList = new ArrayList<FileModelDto>();
			for (String key : upfiles.keySet()) {
				List<FileItem> fiList = upfiles.get(key);
				for (FileItem fi : fiList) {
					FileModelDto mFile = new FileModelDto();
					mFile.setData(fi.get());
					mFile.setFileName(fi.getName());
					mFile.setSavePath(MCConstants.BUSS_COMP + relativePath);
					mFile.setFileSaveName(IdKit.fastSimpleUUID() + "." + FileUtil.ext(fi.getName()));
					mFile.setFieldName(key);
					mFile.setPureFieldName(key.replace("paraMapObj.", "").replace("paraMap1@0#", ""));
					// 是否加密
					boolean isEncry = false;
					// 是否公开
					boolean isPublic = true;
					if (StringUtils.isNotBlank(formId)) {
						String sql = "SELECT T3.UI_DATA\r\n" + "  FROM MS_FORM_COL_MODEL T1\r\n"
								+ "  JOIN MS_ORM_MODEL_COL T2\r\n" + "    ON T1.ORMCOLID = T2.ID\r\n"
								+ "  JOIN MS_FORM_REL_UI_MODEL T3\r\n"
								+ "    ON T3.ID = COALESCE(T1.UI_COMP_ADD, T1.UI_COMP_EDIT)\r\n"
								+ " WHERE T1.FORMID = ? \r\n" + "   AND T2.COL_NO = ?";
						Map<String, Object> mMap = daoSupport.queryForMap(sql,
								new Object[] { formId, mFile.getPureFieldName() });
						if (mMap != null) {
							String uiData = mMap.get("UI_DATA").toString();
							Map<String, Object> uiMap = JsonKit.jsonToMap(uiData, String.class, Object.class);
							isEncry = "1".equals(uiMap.get("ENCRYPTED_STORAGE").toString());
							isPublic = "1".equals(uiMap.get("ACCESS_CONTROL").toString());
						}
					}
					if (isPublic) {
						storageService.uploadPublicFile(relativePath + File.separator + mFile.getFileSaveName(),
								new ByteArrayInputStream(mFile.getData()), false);
					} else {
						storageService.uploadTempFile(relativePath + File.separator + mFile.getFileSaveName(),
								new ByteArrayInputStream(mFile.getData()), isEncry, false);
					}
					mFileList.add(mFile);
				}
			}
			return mFileList;
		} catch (Exception e) {
			e.printStackTrace();
			log.error(e);
			return null;
		}

	}

	/**
	 * @title 删除mc控件上传的文件
	 * @param fileName     保存到磁盘的实际文件名字，带后缀
	 * @param relativePath 保存文件的相对路径 格式：/pro
	 * @description 通过modelAction上传文件
	 * @author yuqian
	 * @updateTime 2022/5/11
	 * @return void
	 * @changelog
	 */
	public static void deleteFile(String fileName, String relativePath) throws StorageException {
//		String path = FilePathKit.separatorsToSystem(relativePath + File.separator + fileName);
		if(fileName.startsWith(File.separator)) {
			fileName = fileName.substring(1, fileName.length());
		}
		String path = FilePathKit.separatorsToSystem(fileName);
		log.info("文件路径::"+path);
		storageService.deleteProtectFile(path);
		storageService.deletePublicFile(path);
	}

	/**
	 * @title 删除mc控件上传的文件
	 * @param filePath 保存文件的路径带文件名
	 * @description 通过modelAction上传文件
	 * @author zhoujun
	 * @updateTime 2022/5/11
	 * @return void
	 * @changelog
	 */
	public static void deleteFile(String filePath) throws StorageException {
//		storageService.deleteProtectFile(filePath);
		storageService.deletePublicFile(filePath);
	}
}

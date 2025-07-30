package moredev.common.execl.model.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;

import moredev.common.execl.ExcelExportUtils;

/**
 * 
 * @Title 导出照片对象类
 * @description 导出照片对象类
 * @ClassName ExportPhoto
 * @author wzy
 * @version 1.0 developer 2020年6月18日 created
 * @see ExcelExportUtils
 * @since 2020年6月18日
 * @Copyright: Copyright (c) 2020
 * @Company: morelean
 */
public class ExportPhotoVo {

	@Column(name = "PHOTO_CELL")
	@JsonProperty("photoCell")
	private String photoCell;

	@Column(name = "PHOTO_PATH")
	@JsonProperty("photoPath")
	private String photoPath;

	public String getPhotoCell() {
		return photoCell;
	}

	public void setPhotoCell(String photoCell) {
		this.photoCell = photoCell;
	}

	public String getPhotoPath() {
		return photoPath;
	}

	public void setPhotoPath(String photoPath) {
		this.photoPath = photoPath;
	}

}

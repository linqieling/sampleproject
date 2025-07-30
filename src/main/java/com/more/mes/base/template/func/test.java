package com.more.mes.base.template.func;

import java.io.InputStream;

import javax.servlet.http.HttpServletRequest;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.http.MultipartFile;
import com.more.fw.api.http.wrapper.MultipartRequest;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.Result;
import com.more.fw.sdk.ServiceFacade;

@RestController
@RequestMapping("/webmvc/api/demo/public")
public class test {
	/**
	 * 上传文件到public公开目录下
	 */ 
	@PostMapping("/upload")
	public Response uploadPublic(HttpServletRequest request) {

		MultipartRequest multipartRequest = (MultipartRequest) (request);
		MultipartFile file = multipartRequest.getFile("file");
		String path = null;
		try {
			// 上传文件到公共区域，返回服务存储路径
			path = ServiceFacade.getStorageService().uploadPublicFile("/test/" + file.getOriginalFilename(),
					file.getInputStream(), false);
		} catch (Exception ex) {
//			LOOGER.info("文件操作失败:" + ex.getMessage());
		}
		return Result.success(path);
	}

	/**
	 * 删除公开目录public下的指定文件
	 * @param path 参数path需要是上面上传方法返回的path
	 */
	@PostMapping("/delete")
	public Response publicDeleteFile(@RequestParam(value = "path") String path) {
		try {
			// 删除公共区域文件
			boolean isSuccess = ServiceFacade.getStorageService().deletePublicFile(path);
		} catch (Exception ex) {
//			LOOGER.info("文件操作失败:" + ex.getMessage());
		}
		return Response.success();
	}

	/**
	 * 读取公开目录public下的指定文件，流方式读取
	 * @param path 参数path需要是上面上传方法返回的path
	 */
	@PostMapping("/open")
	public Response publicOpenFile(@RequestParam(value = "path") String path) {
		InputStream is = null;
		try {
			// 读取公共区域文件
			is = ServiceFacade.getStorageService().openPublicInputStream(path);
		} catch (Exception ex) {
//			LOOGER.info("文件操作失败:" + ex.getMessage());
		}
		return Response.success();
	}
}

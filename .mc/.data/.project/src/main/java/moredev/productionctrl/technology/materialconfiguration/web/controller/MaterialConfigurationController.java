package moredev.productionctrl.technology.materialconfiguration.web.controller;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Map;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;

import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.alibaba.fastjson.JSONArray;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.IoKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.productionctrl.technology.materialconfiguration.qo.AreaInfoAndVerifyDataQo;
import moredev.productionctrl.technology.materialconfiguration.qo.MaterialProQo;
import moredev.productionctrl.technology.materialconfiguration.service.CoMaterialTableService;
import moredev.productionctrl.technology.materialconfiguration.service.MaterialConfigurationCoAreaService;

/**
 *
 * @author 方欣元
 * 2023-03-02
 */
@RestController
@RequestMapping("/webmvc/api/materialConfiguration")
public class MaterialConfigurationController {

//    @Autowired
//    private Logger logging = LoggerFactory.getLogger(Advice.This.class);
    @Autowired
    private MaterialConfigurationCoAreaService coAreaService;
    @Autowired
    private CoMaterialTableService coMaterialTableService;
    /*
     *
     * @description:校验并获取线体数据
     * @param areaInfoaQo
     * @param bindingResult
     * @return: java.lang.Object
     * @author: fxy
     * @time: 2023/3/21 10:29
     */ 
    //校验 获取线体
    @PostMapping("/getAreaInfoAndVerifyData")
    public Object getAreaInfoAndVerifyData(@Valid @RequestBody AreaInfoAndVerifyDataQo areaInfoaQo, BindingResult bindingResult){
        if (bindingResult.hasErrors()) {
            FieldError error = (FieldError) bindingResult.getAllErrors().get(0);
            return Result.fail("201",error.getDefaultMessage(),areaInfoaQo);
        }
        //获取用户登录的凭证信息
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        return coAreaService.getAreaInfoAndVerifyData(areaInfoaQo.getAreaId(),
                userPrincipal.getDataAuth(),areaInfoaQo.getIsValid(), areaInfoaQo.getCheskSn());
    }
    /*
     *
     * @description:查询是否有重复的料站编码
     * @param map
     * @param bindingResult
     * @return: java.lang.Object
     * @author: fxy
     * @time: 2023/3/21 10:29
     */
    @PostMapping("/querySameCode")
    public Object querySameCode(@RequestBody Map<String,Object> map, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            FieldError error = (FieldError) bindingResult.getAllErrors().get(0);
            return Result.fail("201",error.getDefaultMessage(),map);
        }
        //获取用户登录的凭证信息 
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        return coMaterialTableService.querySameCode(map,userPrincipal.getDataAuth());
    }
    /*
     *
     * @description:将指定id的料站编码设置为无效
     * @param map
     * @return: java.lang.Object
     * @author: fxy
     * @time: 2023/3/21 10:30
     */
    @PostMapping("/setNoValidById")
    public Object setNoValidById(@RequestBody Map<String,Object> map){
        UserPrincipal userPrincipal =HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        return coMaterialTableService.setNoValidById(StrKit.toString(map.get("id")),userPrincipal.getDataAuth());
    }
    /*
     *
     * @description:料站表设置保存校验数据
     * @param map
     * @return: java.lang.Object
     * @author: fxy
     * @time: 2023/3/21 10:30
     */
    @PostMapping("/dataCheck")
    public Object dataCheck(@RequestBody Map<String,Object> map){
        UserPrincipal userPrincipal =HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        return coMaterialTableService.dataCheck(map,userPrincipal.getDataAuth());
    }
    /*
     *
     * @description:料站信息Excel导入解析
     * @param multipartFile
     * @return: java.lang.Object
     * @author: fxy
     * @time: 2023/3/21 10:30
     */
    @PostMapping("/fileParsing")
    public Object fileParsing(@RequestParam("file") MultipartFile multipartFile) {
        return coMaterialTableService.fileParsing(multipartFile);
    }
    /*
     *
     * @description:料站信息程式导入解析
     * @param materialProQo
     * @param bindingResult
     * @return: java.lang.Object
     * @author: fxy
     * @time: 2023/3/21 10:31
     */
    @PostMapping("/materialPImport")
    public Object materialPImport(@RequestParam("file") MultipartFile multipartFile,
    		@RequestParam("deviceType") String deviceType,
    		@RequestParam("modelCode") String modelCode ,
    		@RequestParam("device") String device){

        //获取用户登录的凭证信息
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        MaterialProQo materialProQo = new MaterialProQo(multipartFile,deviceType,modelCode, JSONArray.parseArray(device));
        return coMaterialTableService.materialPImport(materialProQo,userPrincipal.getDataAuth());
    }
    /* 
     * @description:下载Excel模板
     * @param
     * @return: java.lang.Object
     * @author: fxy
     * @time: 2023/3/28 9:15
     */
    @PostMapping("/downloadTamplateFile")
    public Object downloadTamplateFile(){
        //从存储介质中，读取指定的文件流（解密）
        InputStream inputStream = null;
        OutputStream fos = null;
        try {
            //这里模拟，所以写死，实际场景可能是从数据库表中读取文件存储路径。
            HttpServletResponse response = HttpRequestContextHolder.getHttpRequestContext().getResponse();
            fos = response.getOutputStream();
			XSSFWorkbook xssfWorkbook = new XSSFWorkbook(
					ServiceFacade.getAppToolService().getExtResourcesPath() + "/料站表物料信息导入模板.xlsx");
            inputStream = xssfWorkbook.getPackagePart().getInputStream();
            response.reset();
            response.setHeader("Content-disposition",
                    "attachment; filename=" + java.net.URLEncoder.encode("料站表物料信息导入模板.xlsx", "UTF-8") + ".xls");
            response.setContentType("application/msexcel");
            xssfWorkbook.write(fos);
            return Result.success("等待下载");
        } catch (FileNotFoundException e) {
            e.printStackTrace();
            return Result.fail("下载失败");
        } catch (IOException e) {
            e.printStackTrace();
            return Result.fail("下载失败");
        } finally {
            //需要注意的是：需要二次开发主动关闭流
            IoKit.close(inputStream);
            IoKit.close(fos);
        }
    }
    /*
     * @description:料站表设置修改校验数据
     * @param map
     * @return: java.lang.Object
     * @author: fxy
     * @time: 2023/3/29 10:04
     */
    @PostMapping("/dataCheckForEdit")
    public Object dataCheckForEdit(@RequestBody Map<String,Object> map){
        UserPrincipal userPrincipal =HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        return coMaterialTableService.dataCheckForEdit(map,userPrincipal.getDataAuth());
    }
    /*
     * @description:打开复制页面时获取数据
     * @param checkId
     * @return: java.lang.Object
     * @author: Kira
     * @time: 2023/3/29 10:40
     */
    @PostMapping("/getCopyData") 
    public Object getCopyData(@RequestParam("checkId") String checkId){
        UserPrincipal userPrincipal =HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        System.out.println("coMaterialTableService is null ? " + (coMaterialTableService == null));
        return coMaterialTableService.getCopyData(checkId,userPrincipal.getDataAuth());
    }
}   

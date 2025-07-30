package com.more.mes.base.template.func;
import java.util.List;
import java.util.Map;

import com.alibaba.fastjson.JSON;
import com.more.mes.util.http.HttpUtil;


/**
 * @Description: 调用bartender打印插件方法封装
 * @Author: caojf
 * @Date: 2020/10/12
 */
public class MorewisPrinter {
    private String _url;

    /**
     * @Description: 构造方法
     * @Param: url 接口链接地址
     * @return:
     * @Author: caojf
     * @Date: 2020/10/12
     */
    public MorewisPrinter(String url) {
        _url = url;
    }

    /**
     * @Description: 发送原始数据方法，一般情况下不使用
     * @Param: code 操作码
     * @Param: data 发送数据
     * @return:
     * @Author: caojf
     * @Date: 2020/10/12
     */
    public Map<String, Object> send(String code, String data) {
        data = data.replace("+", "%2B");
        List<String> mList = HttpUtil.exec(_url, String.format("{\"code\": \"%s\",\"data\": %s }", code, data));
        if ("".equals(mList.get(0))) {
            mList.remove(0);
            mList.add(0, "{\"data\":{\"result\":false,\"message\":\"无法连接到MorewisPrinter服务\"}}");
        }
        Map mMap = (Map)((Map) JSON.parse(mList.get(0))).get("data");
        return mMap;
    }

    /**
     * @Description: 获取模板信息和缩略图
     * @Param: fileName 模板文件名字
     * @return:
     * @Author: caojf
     * @Date: 2020/10/12
     */
    public Map<String, Object> getTemplateInfoAndThumb(String fileName) {
        return send("getTemplateInfoAndThumb", "{ name : \"%s\" }");
    }

    /**
     * @Description: 校验本地模板是否存在
     * @Param: fileName 模板文件名字
     * @Param: md5 模板文md5
     * @return:
     * @Author: caojf
     * @Date: 2020/10/12
     */
    public Map<String, Object> checkTemplateExist(String fileName) {

        return checkTemplateExist(fileName, "");
    }

    /**
     * @Description: 校验本地模板是否存在
     * @Param: fileName 模板文件名字
     * @Param: md5 模板文md5
     * @return:
     * @Author: caojf
     * @Date: 2020/10/12
     */
    public Map<String, Object> checkTemplateExist(String fileName, String md5) {

        return send("checkTemplateExist", String.format("{ name: \"%s\", md5: \"%s\" }", fileName, md5));
    }

    /**
     * @Description: 获取模板信息
     * @Param: fileName 模板文件名字
     * @return:
     * @Author: caojf
     * @Date: 2020/10/12
     */
    public Map<String, Object> getTemplateInfo(String fileName) {

        return send("getTemplateInfo", String.format("{ name: \"%s\" }", fileName));
    }

    /**
     * @Description: 获取模板缩略图
     * @Param: fileName 模板文件名字
     * @return:
     * @Author: caojf
     * @Date: 2020/10/12
     */
    public Map<String, Object> getTemplateThumb(String fileName) {

        return send("getTemplateThumb", String.format("{ name: \"%s\" }", fileName));
    }

    /**
     * @Description: 获取打印机列表
     * @Param:
     * @return:
     * @Author: caojf
     * @Date: 2020/10/12
     */
    public Map<String, Object> getPrinters() {
        return send("getPrinters", "{}");
    }
   /**
     * @Description: 获取模板列表
     * @Param:
     * @return:
     * @Author: caojf
     * @Date: 2020/12/01
     */
    public Map<String, Object> getTemplateNameList() {
        return send("getTemplateNameList", "{}");
    }
    /**
     * @Description: 添加模板到打印服务客户端
     * @Param: fileName 模板文件名字
     * @Param: fileBase64 模板文件base64位字符串
     * @return:
     * @Author: caojf
     * @Date: 2020/10/12
     */
    public Map<String, Object> addTemplate(String fileName, String fileBase64) {
        return send("addTemplate", String.format("{ name: \"%s\", base64: \"%s\" }", fileName, fileBase64));
    }

    /**
     * @Description: 添加模板到打印服务客户端并获取模板缩略图和信息
     * @Param: fileName 模板文件名字
     * @Param: fileBase64 模板文件base64位字符串
     * @return:
     * @Author: caojf
     * @Date: 2020/10/12
     */
    public Map<String, Object> addAndGetTemplateInfo(String fileName, String fileBase64) {
        return send("addAndGetTemplateInfo", String.format("{ name: \"%s\", base64: \"%s\" }", fileName, fileBase64));
    }

    /**
     * @Description: 打印数据
     * @Param: fileName 模板文件名字
     * @Param: printData 打印数据json数组字符串
     * @return:
     * @Author: caojf
     * @Date: 2020/10/12
     */
    public Map<String, Object> printData(String fileName, String printData, String printer, int copiesOfLabel, int numberOfSerialized, boolean isReturnImg) {
        return send("printData", String.format("{ name: \"%s\", data: %s, printer: \"%s\", copiesOfLabel: %s, numberOfSerialized: %s, isReturnImg: \"%s\" }"
                , fileName, printData, printer, copiesOfLabel, numberOfSerialized, isReturnImg ? "true" : "false"));
    }

    /**
     * @Description: 打印数据
     * @Param: fileName 模板文件名字
     * @Param: printData 打印数据json数组字符串
     * @return:
     * @Author: caojf
     * @Date: 2020/10/12
     */
    public Map<String, Object> printData(String fileName, String printData) {
        return printData(fileName, printData, "", 1, 1, false);
    }

    /**
     * @Description: 打印数据
     * @Param: fileName 模板文件名字
     * @Param: printData 打印数据json数组字符串
     * @return:
     * @Author: caojf
     * @Date: 2020/10/12
     */
    public Map<String, Object> printData(String fileName, String printData, String printer) {
        return printData(fileName, printData, printer, 1, 1, false);
    }

    /**
     * @Description: 打印数据
     * @Param: fileName 模板文件名字
     * @Param: printData 打印数据json数组字符串
     * @return:
     * @Author: caojf
     * @Date: 2020/10/12
     */
    public Map<String, Object> printData(String fileName, String printData, String printer, boolean isReturnImg) {
        return printData(fileName, printData, printer, 1, 1, isReturnImg);
    }

    /**
     * @Description: 获取打印图片
     * @Param: fileName 模板文件名字
     * @Param: printData 打印数据json数组字符串
     * @return:
     * @Author: caojf
     * @Date: 2020/10/12
     */
    public Map<String, Object> getPrintImage(String fileName, String printData, String printer, int copiesOfLabel, int numberOfSerialized, boolean isReturnImg) {
        return send("printData", String.format("{ name: \"%s\", data: %s, printer: \"%s\", copiesOfLabel: %s, numberOfSerialized: %s, isReturnImg: \"%s\", isPrint: \"%s\" }"
                , fileName, printData, printer, copiesOfLabel, numberOfSerialized, "true", "false"));
    }

    /**
     * @Description: 获取打印图片
     * @Param: fileName 模板文件名字
     * @Param: printData 打印数据json数组字符串
     * @return:
     * @Author: caojf
     * @Date: 2020/10/12
     */
    public Map<String, Object> getPrintImage(String fileName, String printData) {
        return getPrintImage(fileName, printData, "", 1, 1, false);
    }

    /**
     * @Description: 获取打印图片
     * @Param: fileName 模板文件名字
     * @Param: printData 打印数据json数组字符串
     * @return:
     * @Author: caojf
     * @Date: 2020/10/12
     */
    public Map<String, Object> getPrintImage(String fileName, String printData, String printer) {
        return getPrintImage(fileName, printData, printer, 1, 1, false);
    }

    /**
     * @Description: 获取打印图片
     * @Param: fileName 模板文件名字
     * @Param: printData 打印数据json数组字符串
     * @return:
     * @Author: caojf
     * @Date: 2020/10/12
     */
    public Map<String, Object> getPrintImage(String fileName, String printData, String printer, boolean isReturnImg) {
        return getPrintImage(fileName, printData, printer, 1, 1, isReturnImg);
    }

    /**
     * @Description: 预览打印数据
     * @Param: fileName 模板文件名字
     * @Param: printData 打印数据json数组字符串
     * @return:
     * @Author: caojf
     * @Date: 2020/10/12
     */
    public Map<String, Object> printPreview(String fileName, String printData, String printer, int copiesOfLabel, int numberOfSerialized) {
        return send("printPreview", String.format("{ name: \"%s\", data: %s, printer: \"%s\", copiesOfLabel: %s, numberOfSerialized: %s }",
                fileName, printData, printer, copiesOfLabel, numberOfSerialized));
    }

    /**
     * @Description: 预览打印数据
     * @Param: fileName 模板文件名字
     * @Param: printData 打印数据json数组字符串
     * @return:
     * @Author: caojf
     * @Date: 2020/10/12
     */
    public Map<String, Object> printPreview(String fileName, String printData) {
        return printPreview(fileName, printData, "", 1, 1);
    }

    /**
     * @Description: 预览打印数据
     * @Param: fileName 模板文件名字
     * @Param: printData 打印数据json数组字符串
     * @return:
     * @Author: caojf
     * @Date: 2020/10/12
     */
    public Map<String, Object> printPreview(String fileName, String printData, String printer) {
        return printPreview(fileName, printData, printer, 1, 1);
    }

    /**
     * @Description: 预览打印数据
     * @Param: fileName 模板文件名字
     * @Param: printData 打印数据json数组字符串
     * @return:
     * @Author: caojf
     * @Date: 2020/10/12
     */
    public Map<String, Object> printPreview(String fileName, String printData, int copiesOfLabel, int numberOfSerialized) {
        return printPreview(fileName, printData, "", copiesOfLabel, numberOfSerialized);
    }
}

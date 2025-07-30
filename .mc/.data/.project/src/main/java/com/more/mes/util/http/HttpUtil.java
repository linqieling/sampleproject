package com.more.mes.util.http;

import java.beans.IntrospectionException;
import java.beans.Introspector;
import java.beans.PropertyDescriptor;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.cert.X509Certificate;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.zip.GZIPInputStream;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSession;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

import org.json.JSONObject;

import com.more.fw.common.tools.JsonKit;

/**
 * @author yuqian
 * @version 1.0 developer 2022年10月25日 created
 * @Title http或https接口请求类
 * @description http或https接口请求类
 * @ClassName HttpUtil
 * @Copyright: Copyright (c) 2022
 * @Company: morelean
 * @see HttpUtil
 * @since 2022年10月25日
 */
public class HttpUtil {
    final static String GZIPCODING = "gzip";
    /**
     * 编码
     */
    final static String ENCODING = "UTF-8";

    final static String ENCODINGGBK = "GBK";

    /**
     * 执行http方法的总入口，根据请求地址的协议是https还是http
     * 执行各自的http请求
     *
     * @param url 请求的地址
     * @param map 请求的map参数
     * @return List<String> List.get(0)为请求的结果,list.get(1) 为sessionID
     */
    public static List<String> exec(String url, Map<String, Object> map) {
        return exec("", url, map);
    }

    /**
     * 执行http方法的总入口，根据请求地址的协议是https还是http
     * 执行各自的http请求
     *
     * @param sessionId 传入的sessionID，云标签请求时需要保留sessionID唯一
     * @param url       请求的地址
     * @param map       请求的map参数
     * @return List<String> List.get(0)为请求的结果,list.get(1) 为sessionID
     */
    public static List<String> exec(String sessionId, String url, Map<String, Object> map) {
        if (url.toLowerCase().startsWith("htts")) {
            return https(sessionId, url, map);
        } else {
            return http(sessionId, url, map);
        }
    }

    /**
     * 执行http方法的总入口，根据请求地址的协议是https还是http
     * 执行各自的http请求
     *
     * @param url        请求的地址
     * @param sendString 请求的json信息
     * @return List<String> List.get(0)为请求的结果,list.get(1) 为sessionID
     */
    public static List<String> exec(String url, String sendString) {
        return exec("", url, sendString);
    }

    /**
     * 执行http方法的总入口，根据请求地址的协议是https还是http
     * 执行各自的http请求
     *
     * @param sessionId  传入的sessionID，云标签请求时需要保留sessionID唯一
     * @param url        请求的地址
     * @param sendString 请求的json信息
     * @return List<String> list.get(0) 为sessionID，List.get(1)为请求的结果
     */
    public static List<String> exec(String sessionId, String url, String sendString) {
        if (url.toLowerCase().startsWith("https")) {
            return https(sessionId, url, sendString);
        } else {
            return http(sessionId, url, sendString);
        }
    }

    /**
     * 调用接口 并记录日志
     *
     * @param url
     * @param map
     * @return
     * @throws Exception
     */
    private static List<String> http(String sessionId, String url, Map<String, Object> map) {
        String sendString = new JSONObject(map).toString();
        return http(sessionId, url, sendString);
    }

    /**
     * @param url           接口请求地址
     * @param requestString 接口请求json串
     * @return
     * @throws Exception
     */
    private static List<String> http(String sessionId, String url, String requestString) {
        List<String> lists = new ArrayList<String>();
        // 构建请求参数
        String result = "";
        // 修改 注释掉无用的代码，避免fianllay里面的条件总是false
//        PrintWriter out = null;
//        BufferedReader in = null;
        try {
            URL url2 = new URL(url);
            HttpURLConnection urlCon = (HttpURLConnection) url2.openConnection();
            urlCon.setDoOutput(true);
            urlCon.setDoInput(true);
            urlCon.setRequestMethod("POST");
            urlCon.setRequestProperty("Accept", "application/json"); // 设置接收数据的格式  
            urlCon.setRequestProperty("Content-type", "application/json;charset=UTF-8");//设置发送数据的格式
            if (null != sessionId && !sessionId.equals("")) {
                urlCon.setRequestProperty("Cookie", sessionId);
            }
            urlCon.setConnectTimeout(30000);//连接超时
            urlCon.setReadTimeout(60000);//读取超时 60s
            urlCon.connect();

            // 获取URLConnection对象对应的输出流
            OutputStream os = urlCon.getOutputStream();
            // 参数是键值队 , 不以"?"开始
            os.write(requestString.getBytes("UTF-8"));
            os.flush();
            os.close();

            // 保存第一次请求的sessionid
            String cookieValue = urlCon.getHeaderField("Set-Cookie");
            if (cookieValue != null && !"".equals(cookieValue)
                    && cookieValue.indexOf(";") > 0) {
                sessionId = cookieValue.substring(0, cookieValue.indexOf(";"));
            }

            String encoding = urlCon.getContentEncoding();
            //读取返回接口的内容
            result = readStream(urlCon.getInputStream(), encoding);
        } catch (Exception e) {
            e.printStackTrace();
        } 
        // 修改 注释掉无用的代码，避免fianllay里面的条件总是false
//        finally {// 使用finally块来关闭输出流、输入流
//            try {
//                if (out != null) {
//                    out.close();
//                }
//                if (in != null) {
//                    in.close();
//                }
//            } catch (IOException ex) {
//                ex.printStackTrace();
//            }
//        }
        lists.add(result);
        lists.add(sessionId);
        return lists;
    }


    private static List<String> https(String sessionId, String url, Map<String, Object> map) {
        String sendString =  new JSONObject(map).toString();
        return https(sessionId, url, sendString);
    }

    private static List<String> https(String sessionId, String url, String sendString) {
        List<String> lists = new ArrayList<String>();
        // 构建请求参数
        String result = "";
     // 修改 注释掉无用的代码，避免fianllay里面的条件总是false ，关不掉资源
//        PrintWriter out = null;
//        BufferedReader in = null;
        try {
            trustAllHosts();
            URL url2 = new URL(url);

            HttpsURLConnection urlCon = (HttpsURLConnection) url2.openConnection();
            urlCon.setHostnameVerifier(DO_NOT_VERIFY);
            urlCon.setDoOutput(true);
            urlCon.setDoInput(true);
            urlCon.setConnectTimeout(30000);//连接超时
            urlCon.setReadTimeout(60000);//读取超时 60s
            urlCon.setRequestMethod("POST");
            urlCon.setRequestProperty("Content-type",
                    "application/json;charset=UTF-8");
            if (null != sessionId && !sessionId.equals("")) {
                urlCon.setRequestProperty("Cookie", sessionId);
            }

            // 发送POST请求必须设置如下两行
            urlCon.setDoOutput(true);
            urlCon.setDoInput(true);
            urlCon.connect();

            // 获取URLConnection对象对应的输出流
            OutputStream os = urlCon.getOutputStream();
            // 参数是键值队 , 不以"?"开始
            os.write(sendString.getBytes("UTF-8"));
            os.flush();
            os.close();

            // 保存第一次请求的sessionid
            String cookieValue = urlCon.getHeaderField("Set-Cookie");
            if (cookieValue != null && !"".equals(cookieValue)
                    && cookieValue.indexOf(";") > 0) {
                sessionId = cookieValue.substring(0, cookieValue.indexOf(";"));
            }

            String encoding = urlCon.getContentEncoding();
            result = readStream(urlCon.getInputStream(), encoding);
            lists.add(result);
            lists.add(sessionId);

        } catch (Exception e) {
            e.printStackTrace();
        } 
     // 修改 注释掉无用的代码，避免fianllay里面的条件总是false
//        finally {// 使用finally块来关闭输出流、输入流
//            try {
//                if (out != null) {
//                    out.close();
//                }
//                if (in != null) {
//                    in.close();
//                }
//            } catch (IOException ex) {
//                ex.printStackTrace();
//            }
//        }

        return lists;
    }

    private final static HostnameVerifier DO_NOT_VERIFY = new HostnameVerifier() {
        public boolean verify(String hostname, SSLSession session) {
            return true;
        }
    };

    private static void trustAllHosts() {
        TrustManager[] trustAllCerts = new TrustManager[]{new X509TrustManager() {
            public X509Certificate[] getAcceptedIssuers() {
                return new X509Certificate[]{};
            }

            public void checkClientTrusted(X509Certificate[] chain,
                                           String authType) {
            }

            public void checkServerTrusted(X509Certificate[] chain,
                                           String authType) {
            }
        }};
        try {
            System.setProperty("https.protocols", "SSLv3,TLSv1,TLSv1.1,TLSv1.2");
            //SSLContext sc = SSLContext.getInstance("TLSv1");
            SSLContext sc = SSLContext.getInstance("TLSv1.2");

            sc.init(null, trustAllCerts, new java.security.SecureRandom());
            HttpsURLConnection
                    .setDefaultSSLSocketFactory(sc.getSocketFactory());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 读取将InputStream中的字节读以字符的形式取到字符串中，如果encoding是gzip，那么需要先有GZIPInputStream进行封装
     *
     * @param inputStream InputStream字节流
     * @param encoding    编码格式
     * @return String类型的形式
     * @throws IOException IO异常
     */
    public static String readStream(InputStream inputStream, String encoding) throws Exception {
        StringBuffer buffer = new StringBuffer();
        //ProgressMonitorInputStream pmis = null;
        InputStreamReader inputStreamReader = null;
        GZIPInputStream gZIPInputStream = null;
        if (GZIPCODING.equals(encoding)) {
            gZIPInputStream = new GZIPInputStream(inputStream);
            inputStreamReader = new InputStreamReader(gZIPInputStream, ENCODING);
        } else {
            inputStreamReader = new InputStreamReader(inputStream, ENCODING);
        }

        char[] c = new char[1024];
        int lenI;
        while ((lenI = inputStreamReader.read(c)) != -1) {
            buffer.append(new String(c, 0, lenI));
        }
        if (inputStream != null) {
            inputStream.close();
        }
        if (gZIPInputStream != null) {
            gZIPInputStream.close();
        }
        return buffer.toString();
    }


    public static String map2json(Map<?, ?> map) {
        StringBuilder json = new StringBuilder();
        json.append("{");
        if (map != null && map.size() > 0) {
            for (Object key : map.keySet()) {
                json.append(object2json(key));
                json.append(":");
                json.append(object2json(map.get(key)));
                json.append(",");
            }
            json.setCharAt(json.length() - 1, '}');
        } else {
            json.append("}");
        }
        return json.toString();
    }

    public static String object2json(Object obj) {
        StringBuilder json = new StringBuilder();
        if (obj == null) {
            json.append("\"\"");
        } else if (obj instanceof String || obj instanceof Integer
                || obj instanceof Float || obj instanceof Boolean
                || obj instanceof Short || obj instanceof Double
                || obj instanceof Long || obj instanceof BigDecimal
                || obj instanceof BigInteger || obj instanceof Byte) {
            json.append("\"").append(string2json(obj.toString())).append("\"");
        } else if (obj instanceof Object[]) {
            json.append(array2json((Object[]) obj));
        } else if (obj instanceof List) {
            json.append(list2json((List<?>) obj));
        } else if (obj instanceof Map) {
            json.append(map2json((Map<?, ?>) obj));
        } else if (obj instanceof Set) {
            json.append(set2json((Set<?>) obj));
        } else {
            json.append(bean2json(obj));
        }
        return json.toString();
    }

    public static String list2json(List<?> list) {
        StringBuilder json = new StringBuilder();
        json.append("[");
        if (list != null && list.size() > 0) {
            for (Object obj : list) {
                json.append(object2json(obj));
                json.append(",");
            }
            json.setCharAt(json.length() - 1, ']');
        } else {
            json.append("]");
        }
        return json.toString();
    }

    public static String array2json(Object[] array) {
        StringBuilder json = new StringBuilder();
        json.append("[");
        if (array != null && array.length > 0) {
            for (Object obj : array) {
                json.append(object2json(obj));
                json.append(",");
            }
            json.setCharAt(json.length() - 1, ']');
        } else {
            json.append("]");
        }
        return json.toString();
    }

    public static String string2json(String s) {
        if (s == null)
            return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            switch (ch) {
                case '"':
                    sb.append("\\\"");
                    break;
                case '\\':
                    sb.append("\\\\");
                    break;
                case '\b':
                    sb.append("\\b");
                    break;
                case '\f':
                    sb.append("\\f");
                    break;
                case '\n':
                    sb.append("\\n");
                    break;
                case '\r':
                    sb.append("\\r");
                    break;
                case '\t':
                    sb.append("\\t");
                    break;
                case '/':
                    sb.append("\\/");
                    break;
                default:
                    if (ch >= '\u0000' && ch <= '\u001F') {
                        String ss = Integer.toHexString(ch);
                        sb.append("\\u");
                        for (int k = 0; k < 4 - ss.length(); k++) {
                            sb.append('0');
                        }
                        sb.append(ss.toUpperCase());
                    } else {
                        sb.append(ch);
                    }
            }
        }
        return sb.toString();
    }

    public static String set2json(Set<?> set) {
        StringBuilder json = new StringBuilder();
        json.append("[");
        if (set != null && set.size() > 0) {
            for (Object obj : set) {
                json.append(object2json(obj));
                json.append(",");
            }
            json.setCharAt(json.length() - 1, ']');
        } else {
            json.append("]");
        }
        return json.toString();
    }

    public static String bean2json(Object bean) {
        StringBuilder json = new StringBuilder();
        json.append("{");
        PropertyDescriptor[] props = null;
        try {
            props = Introspector.getBeanInfo(bean.getClass(), Object.class)
                    .getPropertyDescriptors();
        } catch (IntrospectionException e) {
        }
        if (props != null) {
            for (int i = 0; i < props.length; i++) {
                try {
                    String name = object2json(props[i].getName());
                    String value = object2json(props[i].getReadMethod().invoke(
                            bean));
                    json.append(name);
                    json.append(":");
                    json.append(value);
                    json.append(",");
                } catch (Exception e) {
                }
            }
            json.setCharAt(json.length() - 1, '}');
        } else {
            json.append("}");
        }
        return json.toString();
    }

    // 转map
    @SuppressWarnings("rawtypes")
    public static Map<String, String> toMap(String object) {
        Map<String, String> data = JsonKit.jsonToMap(object, String.class, String.class);
        return data;
    }

    // 字符串转时间格式
    public static Date parseDateString(String dateStr) {
        DateFormat[] dateformat = new DateFormat[]{
                new SimpleDateFormat("yyyy-MM-dd"),
                new SimpleDateFormat("yyyy/MM/dd"),
                new SimpleDateFormat("yyyy年MM月dd日"),
                new SimpleDateFormat("yyyyMMdd")};
        for (DateFormat df : dateformat) {
            try {
                return df.parse(dateStr);

            } catch (ParseException e) {
            }
        }
        return null;

    }

    public static <T> T json2Object(String jsonString, Class<T> pojoCalss) {
        if (pojoCalss == null || jsonString == null
                || jsonString.trim().isEmpty()) {
            return null;
        }
        try {
            T pojo = (T) pojoCalss.newInstance();
            Field[] fields = pojo.getClass().getDeclaredFields();

            String simpleName = "";
            for (Field f : fields) {
                try {
                    if (f.getName() == null) {
                        continue;
                    }
                    if (f.getModifiers() > 2) {
                        continue;
                    }
                    f.setAccessible(true);
                    simpleName = f.getType().getSimpleName();

                    String propName = "\"" + f.getName() + "\":";
                    Integer idx = jsonString.indexOf(propName);
                    if (idx == -1) {
                        continue;
                    }
                    Integer idxStart = idx + propName.length();
                    if (jsonString.length() < idxStart) {
                        continue;
                    }

                    String valStart = jsonString.substring(idxStart,
                            idxStart + 1);
                    if (valStart.equals("[")) {
                        valStart = "]";
                    } else if (valStart.equals("{")) {
                        valStart = "}";
                    } else {
                        if (!valStart.equals("\"")) {
                            valStart = ",";
                        }
                    }
                    String propValue = null;
                    Integer idxEnd = -1;
                    if (valStart.equals(",")) {
                        idxEnd = jsonString.indexOf(valStart, idxStart);
                        if (idxEnd == -1) {
                            continue;
                        }
                        propValue = jsonString.substring(idxStart, idxEnd);
                    } else {
                        idxEnd = jsonString.indexOf(valStart, idxStart + 1);
                        if (idxEnd == -1) {
                            continue;
                        }
                        propValue = jsonString.substring(idxStart + 1, idxEnd);
                    }

                    if (propValue == null) {
                        continue;
                    }
                    if (simpleName.equals("String")
                            || simpleName.equals("Object")) {
                        f.set(pojo, propValue);
                        continue;
                    }
                    if (simpleName.equals("Long") || simpleName.equals("long")) {
                        f.set(pojo, getLong(propValue));
                        continue;
                    }
                    if (simpleName.equals("Integer")
                            || simpleName.equals("int")) {
                        f.set(pojo, getInteger(propValue));
                        continue;
                    }
                    if (simpleName.equals("Boolean")) {
                        f.set(pojo, getBoolean(propValue));
                        continue;
                    }
                    if (simpleName.equals("Double")) {
                        f.set(pojo, getDouble(propValue));
                        continue;
                    }
                    if (simpleName.equals("Float")) {
                        f.set(pojo, getFloat(propValue));
                        continue;
                    }
                    if (simpleName.equals("Byte")) {
                        f.set(pojo, getByte(propValue));
                        continue;
                    }
                    if (simpleName.equals("List")) {
                        f.set(pojo, getList(propValue));
                        continue;
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
            return pojo;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static List<String> getList(String propValue) {
        List<String> valList = new ArrayList<String>();
        if (propValue != null && !propValue.trim().isEmpty()) {
            try {
                String[] aptEvents = propValue.replace("\"", "").toLowerCase()
                        .split(",");
                valList = java.util.Arrays.asList(aptEvents);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
        return valList;
    }

    public static Long getLong(String propValue) {
        Long val = 0L;
        try {
            val = Long.parseLong(propValue);
        } catch (Exception el) {
        }
        return val;
    }

    public static Integer getInteger(String propValue) {
        Integer val = 0;
        try {
            val = Integer.parseInt(propValue);
        } catch (Exception el) {
        }
        return val;
    }

    public static Boolean getBoolean(String propValue) {
        Boolean val = ("1".equals(propValue) || "true"
                .equalsIgnoreCase(propValue));
        return val;
    }

    public static Double getDouble(String propValue) {
        Double val = 0D;
        try {
            val = Double.parseDouble(propValue);
        } catch (Exception el) {
        }
        return val;
    }

    public static Float getFloat(String propValue) {
        Float val = 0F;
        try {
            val = Float.parseFloat(propValue);
        } catch (Exception el) {
        }
        return val;
    }

    public static Byte getByte(String propValue) {
        Byte val = 0;
        try {
            val = Byte.parseByte(propValue);
        } catch (Exception el) {
        }
        return val;
    }


    public static String mapConversionJson(Map<?, ?> map) {
        StringBuilder json = new StringBuilder();
        json.append("{");
        if (map != null && map.size() > 0) {
            for (Object key : map.keySet()) {
                json.append(object2json(key));
                System.out.println(object2json(key));
                json.append(":");

                json.append(object2json(map.get(key)));
                json.append("\"");
            }
            json.setCharAt(json.length() - 1, '}');
        } else {
            json.append("}");
        }
        return json.toString();
    }
    
}

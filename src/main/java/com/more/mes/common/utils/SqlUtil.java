package com.more.mes.common.utils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

public class SqlUtil {

	/**
	    *   生成问号占位符
	 * 
	 * @param length 参数数组长度
	 * @return String
	    *     使用方法如下:
	 *     String sql = "SELECT id, name, value FROM entity WHERE id lN (%s)";
	 *     String newSql = String.format(sql, palceHolders(list.size()); //生成带?占位符的Sql
	 */
	@SuppressWarnings("unchecked")
	public static String palceHolders(int length) {
		return String.join(",", Collections.nCopies(length, "?"));
	}
	
	/**
	   *      设置参数值
	 * 
	 * @param obj 参数对象
	 * @return String
	 *    传参数要注意顺序
	 */
	public static Object[] setObjects(Object...vals) {
		List list = new ArrayList<String>();
		for (int i = 0; i < vals.length; i++) {
			//如果是list对象，则全部添加
			if(vals[i] instanceof List) {
				list.addAll((List)vals[i]);
			}else {
				list.add(vals[i]);
			}
		}
		
		return list.toArray();
	}
	/**
	 * @方法描述：获取两个ArrayList的差集
	 * @param firstArrayList  第一个ArrayList
	 * @param secondArrayList 第二个ArrayList
	 * @return resultList 差集ArrayList
	 */
	public static List<String> receiveDefectList(List<String> firstArrayList, List<String> secondArrayList) {
		List<String> resultList = new ArrayList<String>();
		LinkedList<String> result = new LinkedList<String>(firstArrayList);// 大集合用linkedlist
		HashSet<String> othHash = new HashSet<String>(secondArrayList);// 小集合用hashset
		Iterator<String> iter = result.iterator();// 采用Iterator迭代器进行数据的操作
		while (iter.hasNext()) {
			if (othHash.contains(iter.next())) {
				iter.remove();
			}
		}
		resultList = new ArrayList<String>(result);
		return resultList;
	}
	/**
	   *      设置值
	 * 
	 * @param obj 参数象
	 * @param vals 对象值
	 * @return String
	 */
	public static void setValues(Object[] obj,Object...vals) {
		for (int i = 0; i < vals.length; i++) {
			obj[i] = vals[i];
		}
	}
	
	public static void main(String args[]) {
		List ar = new ArrayList<String>();
		ar.add("ar1");
		ar.add("ar2");
		ar.add("ar3");
		Object[] obj = new Object[] {"a","b","c",ar,"d"};
		List list = new ArrayList<String>();
		for (int i = 0; i < obj.length; i++) {
			if(obj[i] instanceof List) {
				list.addAll((List)obj[i]);
			}else {
				list.add(obj[i]);
			}
		}
		System.out.println(list);
	}

}

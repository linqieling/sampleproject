package moredev.productionctrl.empmanage.modelview.component.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.more.buss.db.prduct.model.EmpAmpeliographGrade;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;

import com.more.fw.api.result.Response;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.StrKit;

import moredev.common.cls.command.HumpTurnUtil;
import moredev.productionctrl.empmanage.dao.EmpGrapeFormDao;
import moredev.productionctrl.empmanage.modelview.component.service.EmpGrapeFormService;


@Service
public class EmpGrapeFormServiceImpl implements EmpGrapeFormService {

	@Autowired
	EmpGrapeFormDao empDutyInfoDao;
	/**
	 *
	 *max: 100,min: 90,bgColor: 'blue',textColor: '#fff',borderColor: 'blue'
	 *
	 *
	 *
	 */
	@Override
	public Response getNumRangeColorsList() {
		// TODO Auto-generated method stub
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		List<EmpAmpeliographGrade> empAmpeliographGradeList= empDutyInfoDao.getEmpAmpeliographGradeList(userPrincipal.getDataAuth());
		try {
			//遍历数据 
			List<Map<String, Object>> list=new ArrayList<Map<String,Object>>();
			if (empAmpeliographGradeList.size()>0) {
				for (int i = 0; i < empAmpeliographGradeList.size(); i++) {
					int max=0;
					int min=0;
					Map<String, Object> mapList =new HashMap<String, Object>();					
					//判断是不是最后一个元素，如果是取 相同等级 不是取下个等级
					if(empAmpeliographGradeList.size()-1 == i) {
						int grapeScore = empAmpeliographGradeList.get(i).getGrapeScore().intValue();
						max=grapeScore;
						min =grapeScore;
					}else {
						int grapeScore = empAmpeliographGradeList.get(i).getGrapeScore().intValue();
						int grapeScoreNext = empAmpeliographGradeList.get(i+1).getGrapeScore().intValue();
						max=grapeScoreNext-1;
						min=grapeScore;
					}
					String grapeColor = empAmpeliographGradeList.get(i).getGrapeColor();
					mapList.put("max",max);
					mapList.put("min",min);
					mapList.put("bgColor",grapeColor);
					mapList.put("textColor","FFFFFF");
					mapList.put("borderColor",grapeColor);
					list.add(mapList);
				}
				
			}
			return Result.success(list);
		} catch (Exception e) {
			// TODO: handle exception
			return Result.fail(ResponseCode.SERVER_ERROR.getCode(),e.getMessage());
		}
		
	}
	@Override
	public Response getEmpGrapeFormListByUerdId(Map<String, Object> param) {
		// TODO Auto-generated method stub、
		
		try {
			List<Map<String, Object>> list=new ArrayList<Map<String,Object>>();
			
			String userId = StrKit.toString(param.get("userId"));
			String serachMonth = StrKit.toString(param.get("serachMonth"));
			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
			List<Map<String, Object>> ampeliographs=empDutyInfoDao.getEmpGrapeFormListByUerdId(userId,serachMonth,userPrincipal.getUserId());
			if (ampeliographs.size()>0) {
				Map<String, Object> map =new HashMap<String, Object>();
				String  monthData=StrKit.toString(ampeliographs.get(0).get("MONTH_DATA"));
				String  yearData=StrKit.toString(ampeliographs.get(0).get("YEAR_DATA"));
				String  empName=StrKit.toString(ampeliographs.get(0).get("EMP_NAME"));
				map.put("month", monthData);
				map.put("year", yearData);
				map.put("empName",empName);
				List<Map<String, Object>> scoreMapList=new ArrayList<Map<String,Object>>();
				for (int i = 0; i < ampeliographs.size(); i++) {					
					String singleDayDate= StrKit.toString(ampeliographs.get(i).get("SINGLE_DAY_DATE"));
					String  toTalScore=StrKit.toString(ampeliographs.get(i).get("TOTAL_SCORE"));								
					Map<String, Object> scoreMap =new HashMap<String, Object>();
					scoreMap.put("singleDayDate", singleDayDate);
					scoreMap.put("totalScore", toTalScore);			
					scoreMapList.add(scoreMap);	
				}
				map.put("dailyData",scoreMapList);
				list.add(map);
			}
			return Result.success(HumpTurnUtil.toListCamelCase(list));
		} catch (Exception e) {
			// TODO: handle exception
			return Result.fail(ResponseCode.SERVER_ERROR.getCode(),e.getMessage());
		}
		
		
	}

}

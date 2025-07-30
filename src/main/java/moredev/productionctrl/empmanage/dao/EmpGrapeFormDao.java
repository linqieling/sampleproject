package moredev.productionctrl.empmanage.dao;

import java.util.List;
import java.util.Map;


import com.more.buss.db.prduct.model.EmpAmpeliographGrade;

public interface EmpGrapeFormDao {

	List<EmpAmpeliographGrade> getEmpAmpeliographGradeList(String dataAuth);

	List<Map<String, Object>> getEmpGrapeFormListByUerdId(String userId,String serachMonth, String dataAuth);

}

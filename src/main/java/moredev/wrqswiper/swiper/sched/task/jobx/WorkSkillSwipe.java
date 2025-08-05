package moredev.wrqswiper.swiper.sched.task.jobx;
import com.more.fw.api.timer.JobExecutionException;
import com.more.fw.api.timer.ExecutionWorkContext;
import com.more.fw.api.timer.Job;
import com.more.fw.sdk.ServiceFacade;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.*;


 
/** 
 *
 * @author 王锐奇
 * 2025-07-30
 */
public class WorkSkillSwipe extends wrqSwiperbase implements Job {
  /**
   * ExecutionWorkContext 任务执行上下文
   *  Map<String,Object> params 传人参数
   *  Object result 返回内容
  */
  private static final Logger LOGGER = LoggerFactory.getLogger(WorkSkillSwipe.class);
  @Override
  public void execute(ExecutionWorkContext context) throws JobExecutionException {
    // TODO
    LOGGER.info("【员工技能成长】：扫描开始-------------》start");
    getSwiperSkill();

    LOGGER.info("【员工技能成长】：扫描结束-------------》end");
  } 

  /**
   * 获取调拨单信息
   */
  private void getSwiperSkill() {
    try {
      Date currentDate = new Date(); // 获取当前时间
      LOGGER.info("【员工技能成长】：扫描开始，当前时间：{}", currentDate);

      // 查询 T_EMP_SKILL_INFO 表中 SKILL_LEVEL 不为 '4' 的数据
      String sql = "SELECT * FROM T_EMP_SKILL_INFO WHERE SKILL_LEVEL <> '4'";
      List<Map<String, Object>> records = ServiceFacade.getDaoSupport().queryForMapList(sql);

      int updateCount = 0; // 添加计数器

      for (Map<String, Object> record : records) {
        // 获取记录中的相关字段值
        String skillLevel = (String) record.get("SKILL_LEVEL"); // 注意这里改为字符串类型
        Date levelTime = (Date) record.get("LEVEL_TIME");
        Date startingTime = (Date) record.get("STARTING_TIME");
        String id = (String) record.get("ID"); // 假设有一个唯一标识ID的字段

        // 判断 LEVEL_TIME 是否为空
        Date judgmentTime = levelTime != null ? levelTime : startingTime;
        LOGGER.info("判断时间：{}", judgmentTime);

        // 计算判断时间的四个月后
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(judgmentTime);
        calendar.add(Calendar.MONTH, 4);
        Date fourMonthsLater = calendar.getTime();
        LOGGER.info("四个月后的时间：{}", fourMonthsLater);

        // 判断当前时间是否大于等于四个月后的时间
        if (currentDate.after(fourMonthsLater) || currentDate.equals(fourMonthsLater)) {
          // 升级 SKILL_LEVEL
          Integer newSkillLevel = Integer.parseInt(skillLevel) + 1;
          LOGGER.info("技能等级从 {} 升级到 {}", skillLevel, newSkillLevel);

          // 更新数据库记录
          String updateSql = "UPDATE T_EMP_SKILL_INFO SET SKILL_LEVEL = ?, LEVEL_TIME = ? WHERE ID = ?";
          ServiceFacade.getDaoSupport().executeSQL(updateSql, String.valueOf(newSkillLevel), currentDate, id);
          LOGGER.info("记录 ID={} 的技能等级已更新，新的等级为 {}，LEVEL_TIME 更新为当前时间 {}", id, newSkillLevel, currentDate);

          updateCount++; // 更新计数器
        }
      }

      LOGGER.info("【员工技能成长】：扫描结束，共处理 {} 条记录，更新了 {} 条记录", records.size(), updateCount);

    } catch (Exception e) {
      LOGGER.error("【扫描】失败，错误信息：{}", printError(e));
    }
  }}
package wrqcontroller;
  
import java.math.BigDecimal;

/**
     * 响应对象，用于返回重量下限和上限
     */
    public class WeightResponse {
        private BigDecimal weightLower;
        private BigDecimal weightUpper;

        public BigDecimal getWeightLower() {
            return weightLower;
        }

        public void setWeightLower(BigDecimal weightLower) {
            this.weightLower = weightLower;
        }

        public BigDecimal getWeightUpper() {
            return weightUpper;
        }

        public void setWeightUpper(BigDecimal weightUpper) {
            this.weightUpper = weightUpper;
        }
    }


package GameShared;

import java.io.Serializable;


public class Filter implements Serializable{
    

    public String betRisk;
    public double betLimits;
    public String selectedCriteria;
    public int stars;

    @Override
    public String toString() {
        return "Filter{" +
                "betRisk='" + betRisk + '\'' +
                ", betLimits=" + betLimits +
                ", selectedCriteria='" + selectedCriteria + '\'' +
                ", stars=" + stars +
                '}';
    }
}

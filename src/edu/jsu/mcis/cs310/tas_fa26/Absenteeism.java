
package edu.jsu.mcis.cs310.tas_fa26;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.math.RoundingMode;

public class Absenteeism {

    private Employee employee;
    private LocalDate payperiod;
    private BigDecimal percentage;

    public Absenteeism(Employee employee, LocalDate payperiod, BigDecimal percentage) {
        this.employee = employee;
        this.payperiod = payperiod;
        this.percentage = percentage;
    }

    public Employee getEmployee() {
        return employee;
    }

    public LocalDate getPayperiod() {
        return payperiod;
    }

    public BigDecimal getPercentage() {
        return percentage;
    }

    @Override
    public String toString() {

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd-yyyy");

        return "#" + employee.getBadge().getId() +
               " (Pay Period Starting " + payperiod.format(formatter) +
               "): " + percentage.setScale(2, RoundingMode.HALF_UP).toPlainString() + "%";
    }

}

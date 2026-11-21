package edu.jsu.mcis.cs310.tas_fa26;

import com.github.cliftonlabs.json_simple.JsonObject;
import com.github.cliftonlabs.json_simple.Jsonable;
import com.github.cliftonlabs.json_simple.Jsoner;
import java.io.IOException;
import java.io.Writer;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.math.RoundingMode;

public class Absenteeism implements Jsonable {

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
    
    @Override
    public String toJson() {
        final JsonObject json = toJsonObject();
        return Jsoner.serialize(json);
    }
    @Override
    public void toJson(final Writer writable) throws IOException {
        final JsonObject json = toJsonObject();
        json.toJson(writable);
    }
    private JsonObject toJsonObject() {
        JsonObject json = new JsonObject();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/dd/yyyy");
        json.put("employee", this.employee);
        json.put("payperiod", this.payperiod.format(formatter));
        json.put("percentage", this.percentage.setScale(4));
        return json;
    }

}

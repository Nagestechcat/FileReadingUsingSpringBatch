package com.example.customer_service.config;

import org.apache.camel.builder.RouteBuilder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Component
public class CamelRoute extends RouteBuilder {
    @Override
    public void configure() throws Exception {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

        // Single bill
        from("activemq:queue:waterBillQueue")
                .unmarshal().json() // convert JSON back to Map
                .process(exchange -> {
                    Map<String, Object> bill = exchange.getIn().getBody(Map.class);
                    Object dueDateObj = bill.get("dueDate");
                    if (dueDateObj instanceof List) {
                        List<Integer> dateList = (List<Integer>) dueDateObj;
                        LocalDate date = LocalDate.of(dateList.get(0), dateList.get(1), dateList.get(2));
                        bill.put("dueDate", date.format(formatter));
                    }
                    System.out.println("✅ Received single bill: " + bill);
                })
                .log("✅ Received single bill: ${body}");

        // All bills
        from("activemq:queue:allWaterBillsQueue")
                .unmarshal().json() // convert JSON list to List<Map>
                .process(exchange -> {
                    List<Map<String, Object>> bills = exchange.getIn().getBody(List.class);
                    for (Map<String, Object> bill : bills) {
                        Object dueDateObj = bill.get("dueDate");
                        if (dueDateObj instanceof List) {
                            List<Integer> dateList = (List<Integer>) dueDateObj;
                            LocalDate date = LocalDate.of(dateList.get(0), dateList.get(1), dateList.get(2));
                            bill.put("dueDate", date.format(formatter));
                        }
                    }
                })
                .log("✅ Received all bills: ${body}");
    }
}

package com.example.waterbill_service.config;

import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.component.jackson.JacksonDataFormat;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.stereotype.Component;

@Component
public class CamelRoute extends RouteBuilder {

    @Override
    public void configure() throws Exception {

        // Create ObjectMapper that supports Java 8 date/time
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());

        // Use it in JacksonDataFormat
        JacksonDataFormat jacksonDataFormat = new JacksonDataFormat();
        jacksonDataFormat.setObjectMapper(mapper);

        // Single bill
        from("direct:requestWaterBill")
                .marshal(jacksonDataFormat)
                .to("activemq:queue:waterBillQueue")
                .log("✅ Sent single bill: ${body}");

        // All bills
        from("direct:sendAllBills")
                .marshal(jacksonDataFormat)
                .to("activemq:queue:allWaterBillsQueue")
                .log("✅ Sent all bills: ${body}");
    }
}

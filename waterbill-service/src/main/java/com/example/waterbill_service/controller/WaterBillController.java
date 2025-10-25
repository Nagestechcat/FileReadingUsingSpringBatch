package com.example.waterbill_service.controller;

import com.example.waterbill_service.model.WaterBill;
import com.example.waterbill_service.repository.WaterBillRepository;
import org.apache.camel.CamelContext;
import org.apache.camel.ProducerTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Optional;

@RestController
public class WaterBillController {

    @Autowired
    private CamelContext camelContext;

    @Autowired
    private WaterBillRepository waterBillRepository;

    @PostMapping("/getBill/{ebNumber}")
    public ResponseEntity<String> getBill(@PathVariable String ebNumber) throws Exception {
        ProducerTemplate template = camelContext.createProducerTemplate();
        WaterBill waterBill = waterBillRepository.findByCustomerIdIgnoreCase(ebNumber).orElse(null);

        if (waterBill != null) {
            template.sendBody("direct:requestWaterBill", waterBill); // sends single bill
            return ResponseEntity.ok("Bill sent to Customer Service");
        } else {
            return ResponseEntity.ok("Bill details not found for this EbNumber");
        }
    }

    @PostMapping("/getAllBills")
    public ResponseEntity<String> sendAllBills() throws Exception {
        ProducerTemplate template = camelContext.createProducerTemplate();
        List<WaterBill> allBills = waterBillRepository.findAll();

        if (!allBills.isEmpty()) {
            template.sendBody("direct:sendAllBills", allBills); // consistent route name
            return ResponseEntity.ok("All bills sent to Customer Service");
        } else {
            return ResponseEntity.ok("No bills available to send");
        }
    }

    @GetMapping("/{ebNumber}")
    public Optional<WaterBill> getCustomer(@PathVariable String ebNumber) {
        return waterBillRepository.findByCustomerIdIgnoreCase(ebNumber);
    }
}

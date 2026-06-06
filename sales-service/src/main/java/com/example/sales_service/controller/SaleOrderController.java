package com.example.sales_service.controller;

import com.example.sales_service.model.SaleOrder;
import com.example.sales_service.repository.SaleOrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import java.util.Map;

@RestController
@RequestMapping("/api/sales")
public class SaleOrderController {

    @Autowired
    private SaleOrderRepository repository;

    private final RestTemplate restTemplate = new RestTemplate();

    @PostMapping
    public SaleOrder createOrder(@RequestBody SaleOrder order) {
        // الاتصال بخدمة المخزون عبر اسم الحاوية في شبكة دوكر لطلب السعر
        String inventoryUrl = "http://inventory-service:8081/api/medicines/" + order.getMedicineId();

        try {
            Map<String, Object> medicine = restTemplate.getForObject(inventoryUrl, Map.class);
            double price = (double) medicine.get("price");

            // حساب المبلغ الإجمالي تلقائياً بناءً على السعر القادم من الخدمة الأخرى
            order.setTotalAmount(price * order.getQuantity());
            return repository.save(order);
        } catch (Exception e) {
            throw new RuntimeException("تعذر الاتصال بخدمة المخزون أو الدواء غير موجود!");
        }
    }
}
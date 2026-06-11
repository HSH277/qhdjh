package com.example.order;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

/**
 * 订单接口测试
 */
@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    static String createdOrderNo;

    @Test
    @org.junit.jupiter.api.Order(1)
    void testCreateOrder() throws Exception {
        String json = """
                {
                    "userId": 1,
                    "address": "北京市海淀区xxx小区",
                    "phone": "13800001111",
                    "remark": "请尽快发货",
                    "items": [
                        {
                            "productId": 1,
                            "productName": "无线蓝牙耳机",
                            "productPrice": 299.00,
                            "quantity": 2
                        },
                        {
                            "productId": 3,
                            "productName": "纯棉T恤 男款",
                            "productPrice": 89.00,
                            "quantity": 1
                        }
                    ]
                }
                """;

        MvcResult result = mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("下单成功"))
                .andExpect(jsonPath("$.data.orderNo").isNotEmpty())
                .andExpect(jsonPath("$.data.totalAmount").value(687.00))
                .andExpect(jsonPath("$.data.status").value("PENDING"))
                .andReturn();

        // 保存订单号用于后续测试
        String responseBody = result.getResponse().getContentAsString();
        createdOrderNo = objectMapper.readTree(responseBody).path("data").path("orderNo").asText();
        System.out.println("创建订单成功, 订单号: " + createdOrderNo);
    }

    @Test
    @org.junit.jupiter.api.Order(2)
    void testGetOrderDetail() throws Exception {
        mockMvc.perform(get("/api/orders/detail").param("orderNo", createdOrderNo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.orderNo").value(createdOrderNo))
                .andExpect(jsonPath("$.data.items", hasSize(2)));
    }

    @Test
    @org.junit.jupiter.api.Order(3)
    void testListOrders() throws Exception {
        mockMvc.perform(get("/api/orders")
                        .param("page", "1")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.records", hasSize(greaterThan(0))));
    }

    @Test
    @org.junit.jupiter.api.Order(4)
    void testListOrdersWithFilter() throws Exception {
        mockMvc.perform(get("/api/orders")
                        .param("userId", "1")
                        .param("status", "PENDING")
                        .param("page", "1")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @org.junit.jupiter.api.Order(5)
    void testUpdateStatus() throws Exception {
        // 先查出订单ID
        MvcResult detail = mockMvc.perform(get("/api/orders/detail").param("orderNo", createdOrderNo))
                .andReturn();
        String body = detail.getResponse().getContentAsString();
        long orderId = objectMapper.readTree(body).path("data").path("id").asLong();

        mockMvc.perform(put("/api/orders/" + orderId + "/status").param("status", "PAID"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @org.junit.jupiter.api.Order(6)
    void testCancelOrder_Fail() throws Exception {
        // 已付款的订单不能取消
        MvcResult detail = mockMvc.perform(get("/api/orders/detail").param("orderNo", createdOrderNo))
                .andReturn();
        String body = detail.getResponse().getContentAsString();
        long orderId = objectMapper.readTree(body).path("data").path("id").asLong();

        mockMvc.perform(put("/api/orders/" + orderId + "/cancel"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));
    }

    @Test
    @org.junit.jupiter.api.Order(7)
    void testDeleteOrder() throws Exception {
        MvcResult detail = mockMvc.perform(get("/api/orders/detail").param("orderNo", createdOrderNo))
                .andReturn();
        String body = detail.getResponse().getContentAsString();
        long orderId = objectMapper.readTree(body).path("data").path("id").asLong();

        mockMvc.perform(delete("/api/orders/" + orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @org.junit.jupiter.api.Order(8)
    void testGetDeletedOrder_NotFound() throws Exception {
        mockMvc.perform(get("/api/orders/detail").param("orderNo", createdOrderNo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(404));
    }
}

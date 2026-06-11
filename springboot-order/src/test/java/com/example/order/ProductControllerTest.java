package com.example.order;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

/**
 * 商品 CRUD 接口测试用例
 *
 * 覆盖: 正常流程 + 异常场景
 */
@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    static Long createdProductId;

    // ==================== 添加商品 ====================

    @Test
    @Order(1)
    void testAddProduct_Success() throws Exception {
        String json = """
                {
                    "name": "测试商品-蓝牙音箱",
                    "description": "高品质蓝牙音箱",
                    "price": 199.00,
                    "stock": 50,
                    "category": "电子产品"
                }
                """;

        String response = mockMvc.perform(post("/products/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("添加成功"))
                .andExpect(jsonPath("$.data.id").isNumber())
                .andExpect(jsonPath("$.data.name").value("测试商品-蓝牙音箱"))
                .andExpect(jsonPath("$.data.price").value(199.00))
                .andExpect(jsonPath("$.data.stock").value(50))
                .andExpect(jsonPath("$.data.status").value(1))
                .andReturn().getResponse().getContentAsString();

        createdProductId = objectMapper.readTree(response).path("data").path("id").asLong();
    }

    @Test
    @Order(2)
    void testAddProduct_NoName_Fail() throws Exception {
        String json = """
                {
                    "price": 99.00,
                    "stock": 10
                }
                """;

        mockMvc.perform(post("/products/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value(containsString("商品名称不能为空")));
    }

    @Test
    @Order(3)
    void testAddProduct_NegativePrice_Fail() throws Exception {
        String json = """
                {
                    "name": "测试商品",
                    "price": -10.00,
                    "stock": 10
                }
                """;

        mockMvc.perform(post("/products/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value(containsString("价格必须大于0")));
    }

    @Test
    @Order(4)
    void testAddProduct_NegativeStock_Fail() throws Exception {
        String json = """
                {
                    "name": "测试商品",
                    "price": 99.00,
                    "stock": -5
                }
                """;

        mockMvc.perform(post("/products/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value(containsString("库存不能为负数")));
    }

    // ==================== 查询商品 ====================

    @Test
    @Order(5)
    void testGetProduct_Success() throws Exception {
        mockMvc.perform(get("/products/" + createdProductId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(createdProductId))
                .andExpect(jsonPath("$.data.name").value("测试商品-蓝牙音箱"));
    }

    @Test
    @Order(6)
    void testGetProduct_NotFound() throws Exception {
        mockMvc.perform(get("/products/99999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(404))
                .andExpect(jsonPath("$.message").value(containsString("商品不存在")));
    }

    // ==================== 分页查询 ====================

    @Test
    @Order(7)
    void testQueryProducts_All() throws Exception {
        mockMvc.perform(get("/products/query")
                        .param("page", "1")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data", hasSize(greaterThan(0))))
                .andExpect(jsonPath("$.pageResult").isNotEmpty())
                .andExpect(jsonPath("$.pageResult.page").value(1));
    }

    @Test
    @Order(8)
    void testQueryProducts_ByName() throws Exception {
        mockMvc.perform(get("/products/query")
                        .param("name", "蓝牙")
                        .param("page", "1")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data", hasSize(greaterThan(0))));
    }

    @Test
    @Order(9)
    void testQueryProducts_ByCategory() throws Exception {
        mockMvc.perform(get("/products/query")
                        .param("category", "电子产品")
                        .param("page", "1")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    // ==================== 更新商品 ====================

    @Test
    @Order(10)
    void testUpdateProduct_Success() throws Exception {
        String json = """
                {
                    "id": %d,
                    "name": "测试商品-蓝牙音箱(已更新)",
                    "price": 179.00
                }
                """.formatted(createdProductId);

        mockMvc.perform(put("/products/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("更新成功"));
    }

    @Test
    @Order(11)
    void testUpdateProduct_NoId_Fail() throws Exception {
        String json = """
                {
                    "name": "没有ID的商品"
                }
                """;

        mockMvc.perform(put("/products/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value(containsString("商品ID不能为空")));
    }

    @Test
    @Order(12)
    void testUpdateProduct_NotFound_Fail() throws Exception {
        String json = """
                {
                    "id": 99999,
                    "name": "不存在的商品"
                }
                """;

        mockMvc.perform(put("/products/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(404))
                .andExpect(jsonPath("$.message").value(containsString("商品不存在")));
    }

    // ==================== 删除商品 ====================

    @Test
    @Order(13)
    void testDeleteProduct_Success() throws Exception {
        mockMvc.perform(delete("/products/delete/" + createdProductId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("删除成功"));
    }

    @Test
    @Order(14)
    void testDeleteProduct_NotFound_Fail() throws Exception {
        mockMvc.perform(delete("/products/delete/99999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(404))
                .andExpect(jsonPath("$.message").value(containsString("商品不存在")));
    }

    @Test
    @Order(15)
    void testGetDeletedProduct_NotFound() throws Exception {
        mockMvc.perform(get("/products/" + createdProductId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(404));
    }

    // ==================== 异常场景 ====================

    @Test
    @Order(16)
    void testInvalidJson_Fail() throws Exception {
        mockMvc.perform(post("/products/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{invalid json}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value(containsString("请求体解析失败")));
    }

    @Test
    @Order(17)
    void testMethodNotAllowed_Fail() throws Exception {
        mockMvc.perform(patch("/products/add"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.code").value(405));
    }
}

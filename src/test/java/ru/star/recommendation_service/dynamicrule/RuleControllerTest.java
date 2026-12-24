package ru.star.recommendation_service.dynamicrule;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class RuleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void createsListsAndDeletesRule() throws Exception {
        String requestBody = """
                {
                  "product_name": "Простой кредит",
                  "product_id": "ab138afb-f3ba-4a93-b74f-0fcee86d447f",
                  "product_text": "Откройте мир выгодных кредитов с нами!",
                  "rule": [
                    {
                      "query": "USER_OF",
                      "arguments": ["CREDIT"],
                      "negate": true
                    }
                  ]
                }
                """;

        // 1. создание: 200 и id в ответе
        MvcResult createResult = mockMvc.perform(post("/rule")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.product_name").value("Простой кредит"))
                .andReturn();

        String id = JsonPath.read(
                createResult.getResponse().getContentAsString(),
                "$.id"
        );

        // 2. список: 200 и массив data
        mockMvc.perform(get("/rule"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isArray());

        // 3. удаление по UUID правила: 204
        mockMvc.perform(delete("/rule/{id}", id))
                .andExpect(status().isNoContent());
    }
}
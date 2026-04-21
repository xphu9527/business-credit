package com.lesheng.interfaces;

import com.lesheng.application.service.CreditCardAppService;
import com.lesheng.context.UserContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 礼品卡管理接口：列表分页参数与用户维度过滤行为。
 * <p>使用 standalone MockMvc，避免多模块工程无启动类时 {@code @WebMvcTest} 切片未装载控制器的问题。
 */
@ExtendWith(MockitoExtension.class)
class CreditManageControllerTest {

    @Mock
    private CreditCardAppService creditCardAppService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new CreditManageController(creditCardAppService)).build();
    }

    @AfterEach
    void tearDown() {
        UserContext.clear();
    }

    @Test
    void list_whenUserHasUserRole_passesUserIdToService() throws Exception {
        UserContext.setCurrentUser(new UserContext.LoginUser(42L, "u", List.of("USER"), "JWT"));
        Map<String, Object> body = Map.of("rows", List.of(), "total", 0L);
        when(creditCardAppService.findList(isNull(), isNull(), eq(1), eq(10), eq(42L))).thenReturn(body);

        mockMvc.perform(get("/credit/list").param("page", "1").param("size", "10").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errcode").exists());

        verify(creditCardAppService).findList(isNull(), isNull(), eq(1), eq(10), eq(42L));
    }

    @Test
    void list_whenUserHasAdminRole_passesNullUserIdForFullVisibility() throws Exception {
        UserContext.setCurrentUser(new UserContext.LoginUser(1L, "admin", List.of("ADMIN"), "JWT"));
        Map<String, Object> body = Map.of("rows", List.of(), "total", 0L);
        when(creditCardAppService.findList(isNull(), isNull(), eq(1), eq(10), isNull())).thenReturn(body);

        mockMvc.perform(get("/credit/list").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        verify(creditCardAppService).findList(isNull(), isNull(), eq(1), eq(10), isNull());
    }

    @Test
    void list_clampsInvalidPageAndSizeBeforeCallingService() throws Exception {
        UserContext.setCurrentUser(new UserContext.LoginUser(1L, "admin", List.of("ADMIN"), "JWT"));
        Map<String, Object> body = Map.of("rows", List.of(), "total", 0L);
        when(creditCardAppService.findList(isNull(), isNull(), eq(1), eq(10), isNull())).thenReturn(body);

        mockMvc.perform(get("/credit/list").param("page", "0").param("size", "500").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        verify(creditCardAppService).findList(isNull(), isNull(), eq(1), eq(10), isNull());
    }
}

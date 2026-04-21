package com.lesheng.interfaces;

import com.lesheng.application.service.CreditCardAppService;
import com.lesheng.bean.ErrorMsg;
import com.lesheng.context.UserContext;
import com.lesheng.controller.BaseController;
import com.lesheng.domain.entity.CreditInfo;
import com.lesheng.enums.ErrorCodeEnum;
import com.lesheng.enums.RoleEnum;
import com.lesheng.interfaces.command.CreateCreditCardRequest;
import com.lesheng.interfaces.command.UpdateCreditCardRequest;
import com.lesheng.interfaces.query.QueryCreditCardRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 礼品卡前端控制器 (DDD架构)
 *
 * @author xphu
 * @version 2.0
 * @date 2026/03/01
 **/
@RestController
@RequestMapping(value = "/credit")
@Slf4j
@RequiredArgsConstructor
public class CreditManageController extends BaseController {
    private final CreditCardAppService creditCardAppService;


    /**
     * 查询礼品卡列表（分页）
     *
     * @param creditNo 礼品卡编号（精确查询）
     * @param cardName 礼品卡名称（精确查询）
     * @param page 页码
     * @param size 每页条数
     * @return 礼品卡列表
     */
    @GetMapping(value = "/list")
    public ErrorMsg list(@RequestParam(required = false) String creditNo,
                         @RequestParam(required = false) String cardName,
                         @RequestParam(defaultValue = "1") Integer page,
                         @RequestParam(defaultValue = "10") Integer size) {
        // 参数校验：确保页码和每页条数合法
        if (page < 1) {
            page = 1;
        }
        if (size < 1 || size > 100) {
            size = 10;
        }
        
        Long userId = null;
        List<String> roles = UserContext.getCurrentUser() != null ? UserContext.getCurrentUser().getRoles() : List.of();
        boolean hasAdminOrOperator = roles.stream().anyMatch(r -> RoleEnum.ADMIN.code().equals(r) || RoleEnum.OPERATOR.code().equals(r));
        if (!hasAdminOrOperator) {
            userId = UserContext.getCurrentUser() != null ? UserContext.getCurrentUser().getUserId() : null;
        }
        
        Map<String, Object> result = creditCardAppService.findList(creditNo, cardName, page, size, userId);
        return new ErrorMsg(ErrorCodeEnum.SUCCESS.code(), ErrorCodeEnum.SUCCESS.msg(), result);
    }

    /**
     * 更新礼品卡
     */
    @PostMapping(value = "/update")
    public ErrorMsg update(@Valid @RequestBody UpdateCreditCardRequest request) {
        creditCardAppService.updateCreditCard(request);
        return new ErrorMsg(ErrorCodeEnum.SUCCESS.code(), ErrorCodeEnum.SUCCESS.msg());
    }

    /**
     * 删除礼品卡
     */
    @PostMapping(value = "/delete")
    public ErrorMsg delete(@Valid @RequestBody QueryCreditCardRequest request) {
        creditCardAppService.deleteCreditCard(request.getId());
        return new ErrorMsg(ErrorCodeEnum.SUCCESS.code(), ErrorCodeEnum.SUCCESS.msg());
    }

    /**
     * 新增礼品卡
     */
    @PostMapping(value = "/save")
    public ErrorMsg save(@Valid @RequestBody CreateCreditCardRequest request) {
        creditCardAppService.createCreditCard(request);
        return new ErrorMsg(ErrorCodeEnum.SUCCESS.code(), ErrorCodeEnum.SUCCESS.msg());
    }

    /**
     * 新增礼品卡
     * 该方法用于根据ID查询礼品卡信息
     * 使用POST请求方式，请求路径为/find/{id}
     *
     * @param request 包含查询ID的请求对象，使用@Valid注解进行参数校验
     * @return 返回操作结果，包含错误码和错误信息
     */
    @PostMapping(value = "/findById")
    public ErrorMsg find(@Valid @RequestBody QueryCreditCardRequest request) {
        CreditInfo creditCard = creditCardAppService.findCreditCard(request.getId());
        return new ErrorMsg(ErrorCodeEnum.SUCCESS.code(), ErrorCodeEnum.SUCCESS.msg(), creditCard);
    }

    /**
     * 批量删除礼品卡
     */
    @PostMapping(value = "/batch-delete")
    public ErrorMsg batchDelete(@RequestBody List<Long> ids) {
        creditCardAppService.batchDeleteCreditCard(ids);
        return new ErrorMsg(ErrorCodeEnum.SUCCESS.code(), ErrorCodeEnum.SUCCESS.msg());
    }
}

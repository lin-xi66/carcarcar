package com.carrental.backend.controller;

import com.carrental.backend.common.ApiResponse;
import com.carrental.backend.dto.ReturnSettleRequest;
import com.carrental.backend.service.RentOrderService;
import com.carrental.backend.vo.RentOrderVO;
import com.carrental.backend.vo.ReturnRecordVO;
import com.carrental.backend.vo.ReturnSettleVO;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class RentOrderController {

    private final RentOrderService rentOrderService;

    public RentOrderController(RentOrderService rentOrderService) {
        this.rentOrderService = rentOrderService;
    }

    @GetMapping("/user/{userId}")
    public ApiResponse<List<RentOrderVO>> getUserOrders(@PathVariable Long userId) {
        return ApiResponse.success(rentOrderService.getOrdersByUserId(userId));
    }

    @GetMapping("/status")
    public ApiResponse<List<RentOrderVO>> getOrdersByStatus(@RequestParam Integer status) {
        return ApiResponse.success(rentOrderService.getOrdersByStatus(status));
    }

    /** 员工端确认交车：仅允许状态为「待交车」的订单 */
    @PostMapping("/employee/{orderId}/deliver")
    public ApiResponse<RentOrderVO> employeeDeliver(@PathVariable Long orderId) {
        return ApiResponse.success(rentOrderService.deliverOrder(orderId));
    }

    /** 员工端：本人经办且已完成的订单记录 */
    @GetMapping("/employee/my-records")
    public ApiResponse<List<RentOrderVO>> employeeMyRecords(
            @RequestParam Long employeeId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "50") int size) {
        return ApiResponse.success(rentOrderService.getEmployeeCompletedOrders(employeeId, keyword, page, size));
    }

    /** 员工端：本人办理的还车登记（returnrecord） */
    @GetMapping("/employee/return-records")
    public ApiResponse<List<ReturnRecordVO>> employeeReturnRecords(
            @RequestParam Long employeeId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "50") int size) {
        return ApiResponse.success(rentOrderService.getEmployeeReturnRecords(employeeId, keyword, page, size));
    }

    @GetMapping("/search")
    public ApiResponse<RentOrderVO> searchOrder(
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String orderNo) {
        RentOrderVO order = null;
        if (orderNo != null && !orderNo.isBlank()) {
            order = rentOrderService.findOrderByOrderNo(orderNo.trim());
        } else if (phone != null && !phone.isBlank()) {
            order = rentOrderService.findReturnOrderByPhone(phone.trim());
        }
        if (order == null) {
            return ApiResponse.error(404, "未找到符合条件的订单");
        }
        return ApiResponse.success(order);
    }

    @PostMapping("/settle")
    public ApiResponse<ReturnSettleVO> settleReturn(@RequestBody ReturnSettleRequest request) {
        ReturnSettleVO result = rentOrderService.calculateSettlement(request);
        return ApiResponse.success(result);
    }

    @GetMapping("/manager/list")
    public ApiResponse<List<RentOrderVO>> getAllOrders(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String orderNo) {
        return ApiResponse.success(rentOrderService.getAllOrders(page, size, status, phone, orderNo));
    }

    @GetMapping("/manager/{orderId}")
    public ApiResponse<RentOrderVO> getOrderById(@PathVariable Long orderId) {
        return ApiResponse.success(rentOrderService.getOrderById(orderId));
    }

    @PostMapping("/manager")
    public ApiResponse<RentOrderVO> createOrder(@RequestBody RentOrderVO request) {
        return ApiResponse.success(rentOrderService.createOrder(request));
    }

    @PutMapping("/manager/{orderId}")
    public ApiResponse<RentOrderVO> updateOrder(
            @PathVariable Long orderId,
            @RequestBody RentOrderVO request) {
        return ApiResponse.success(rentOrderService.updateOrder(orderId, request));
    }

    @DeleteMapping("/manager/{orderId}")
    public ApiResponse<String> deleteOrder(@PathVariable Long orderId) {
        rentOrderService.deleteOrder(orderId);
        return ApiResponse.success("订单删除成功");
    }
}

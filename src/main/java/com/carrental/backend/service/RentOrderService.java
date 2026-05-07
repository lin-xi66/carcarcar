package com.carrental.backend.service;

import com.carrental.backend.dto.ReturnSettleRequest;
import com.carrental.backend.vo.RentOrderVO;
import com.carrental.backend.vo.ReturnRecordVO;
import com.carrental.backend.vo.ReturnSettleVO;

import java.util.List;

public interface RentOrderService {

    List<RentOrderVO> getOrdersByUserId(Long userId);

    List<RentOrderVO> getOrdersByStatus(Integer status);

    /** 员工作为经办人的已完成订单（分页 + 可选关键词） */
    List<RentOrderVO> getEmployeeCompletedOrders(Long employeeId, String keyword, int page, int size);

    RentOrderVO findReturnOrderByPhone(String phone);

    RentOrderVO findReturnOrderByOrderNo(String orderNo);

    RentOrderVO findOrderByOrderNo(String orderNo);

    ReturnSettleVO calculateSettlement(ReturnSettleRequest request);

    RentOrderVO deliverOrder(Long orderId);

    List<ReturnRecordVO> getReturnRecords(int page, int size);

    /** 员工本人办理的还车登记记录 */
    List<ReturnRecordVO> getEmployeeReturnRecords(Long employeeId, String keyword, int page, int size);

    List<RentOrderVO> getAllOrders(int page, int size, Integer status, String phone, String orderNo);

    RentOrderVO getOrderById(Long orderId);

    RentOrderVO createOrder(RentOrderVO request);

    RentOrderVO updateOrder(Long orderId, RentOrderVO request);

    void deleteOrder(Long orderId);
}

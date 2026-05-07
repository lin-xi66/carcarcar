package com.carrental.backend.service.impl;

import com.carrental.backend.dto.ReturnSettleRequest;
import com.carrental.backend.exception.BusinessException;
import com.carrental.backend.mapper.CarMapper;
import com.carrental.backend.mapper.RentOrderMapper;
import com.carrental.backend.service.RentOrderService;
import com.carrental.backend.vo.CarMileageVO;
import com.carrental.backend.vo.RentOrderVO;
import com.carrental.backend.vo.ReturnRecordVO;
import com.carrental.backend.vo.ReturnSettleVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Service
public class RentOrderServiceImpl implements RentOrderService {

    private static final Map<Integer, String> STATUS_MAP = Map.of(
        1, "待交车",
        2, "待还车",
        3, "已完成"
    );

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final RentOrderMapper rentOrderMapper;
    private final CarMapper carMapper;

    public RentOrderServiceImpl(RentOrderMapper rentOrderMapper, CarMapper carMapper) {
        this.rentOrderMapper = rentOrderMapper;
        this.carMapper = carMapper;
    }

    @Override
    public List<RentOrderVO> getOrdersByUserId(Long userId) {
        List<RentOrderVO> orders = rentOrderMapper.selectByUserId(userId);
        orders.forEach(this::fillStatusText);
        return orders;
    }

    @Override
    public List<RentOrderVO> getOrdersByStatus(Integer status) {
        List<RentOrderVO> orders = rentOrderMapper.selectByStatus(status);
        orders.forEach(this::fillStatusText);
        return orders;
    }

    @Override
    public List<RentOrderVO> getEmployeeCompletedOrders(Long employeeId, String keyword, int page, int size) {
        if (employeeId == null || employeeId < 1) {
            throw new BusinessException(400, "无效的员工编号");
        }
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), 200);
        int offset = (safePage - 1) * safeSize;
        String kw = (keyword != null && !keyword.isBlank()) ? keyword.trim() : null;
        List<RentOrderVO> orders = rentOrderMapper.selectEmployeeCompletedOrders(employeeId, kw, offset, safeSize);
        orders.forEach(this::fillStatusText);
        return orders;
    }

    @Override
    public RentOrderVO findReturnOrderByPhone(String phone) {
        RentOrderVO order = rentOrderMapper.selectLatestReturnByPhone(phone);
        if (order != null) fillStatusText(order);
        return order;
    }

    @Override
    public RentOrderVO findReturnOrderByOrderNo(String orderNo) {
        RentOrderVO order = rentOrderMapper.selectReturnByOrderNo(orderNo);
        if (order != null) fillStatusText(order);
        return order;
    }

    @Override
    public RentOrderVO findOrderByOrderNo(String orderNo) {
        RentOrderVO order = rentOrderMapper.selectByOrderNo(orderNo);
        if (order != null) fillStatusText(order);
        return order;
    }

    @Override
    @Transactional
    public ReturnSettleVO calculateSettlement(ReturnSettleRequest request) {
        RentOrderVO order = rentOrderMapper.selectById(request.getOrderId());
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (order.getStatus() == null || order.getStatus() != 2) {
            throw new BusinessException("只有待还车订单可以办理还车");
        }
        if (request.getCurrentMileage() == null || request.getCurrentMileage() <= 0) {
            throw new BusinessException("请输入有效的还车里程数");
        }

        CarMileageVO mileage = carMapper.selectMileageInfo(order.getCarId());
        if (mileage == null) {
            throw new BusinessException("车辆信息不存在");
        }

        long hours = Duration.between(order.getRentStartTime(), order.getRentEndTime()).toHours();
        int rentalDays = (int) Math.max(1, Math.ceil(hours / 24.0));

        int availPerDay = mileage.getAvailabMileage() != null ? mileage.getAvailabMileage() : 0;
        int totalAllowed = availPerDay * rentalDays;

        int carStored = mileage.getCurrentMileage() != null ? mileage.getCurrentMileage() : 0;
        int returnMileage = request.getCurrentMileage();
        int actualDriven = returnMileage - carStored;
        if (actualDriven < 0) actualDriven = 0;

        int overMileage = Math.max(0, actualDriven - totalAllowed);

        int extraPerKm = mileage.getExtraMoney() != null ? mileage.getExtraMoney() : 0;
        BigDecimal overFee = BigDecimal.valueOf(overMileage).multiply(BigDecimal.valueOf(extraPerKm));
        BigDecimal damage = request.getDamageCost() != null ? request.getDamageCost() : BigDecimal.ZERO;
        BigDecimal totalExtra = overFee.add(damage);

        ReturnSettleVO vo = new ReturnSettleVO();
        vo.setOrderNo(order.getOrderNo());
        vo.setBrand(order.getBrand());
        vo.setModel(order.getModel());
        vo.setPlateNumber(order.getPlateNumber());
        vo.setCustomerName(order.getCustomerName());
        vo.setRentalDays(rentalDays);
        vo.setAvailableMileagePerDay(availPerDay);
        vo.setTotalAllowedMileage(totalAllowed);
        vo.setCarStoredMileage(carStored);
        vo.setReturnMileage(returnMileage);
        vo.setActualDriven(actualDriven);
        vo.setOverMileage(overMileage);
        vo.setExtraMoneyPerKm(BigDecimal.valueOf(extraPerKm));
        vo.setOverMileageFee(overFee);
        vo.setDamageCost(damage);
        vo.setTotalExtraFee(totalExtra);

        rentOrderMapper.insertReturnRecord(order.getOrderId(), returnMileage, damage);
        rentOrderMapper.updateStatus(order.getOrderId(), 3);
        carMapper.updateStatusAndMileage(order.getCarId(), 1, returnMileage);

        return vo;
    }

    @Override
    @Transactional
    public RentOrderVO deliverOrder(Long orderId) {
        RentOrderVO order = rentOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }
        if (order.getStatus() == null || order.getStatus() != 1) {
            throw new BusinessException("只有待交车订单可以办理交车");
        }

        rentOrderMapper.updateStatus(orderId, 2);
        carMapper.updateStatus(order.getCarId(), 2);
        return getOrderById(orderId);
    }

    @Override
    public List<ReturnRecordVO> getReturnRecords(int page, int size) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.max(size, 1);
        int offset = (safePage - 1) * safeSize;
        return rentOrderMapper.selectReturnRecords(offset, safeSize);
    }

    @Override
    public List<ReturnRecordVO> getEmployeeReturnRecords(Long employeeId, String keyword, int page, int size) {
        if (employeeId == null || employeeId < 1) {
            throw new BusinessException(400, "无效的员工编号");
        }
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), 200);
        int offset = (safePage - 1) * safeSize;
        String kw = (keyword != null && !keyword.isBlank()) ? keyword.trim() : null;
        return rentOrderMapper.selectEmployeeReturnRecords(employeeId, kw, offset, safeSize);
    }

    @Override
    public List<RentOrderVO> getAllOrders(int page, int size, Integer status, String phone, String orderNo) {
        int offset = (page - 1) * size;
        List<RentOrderVO> orders = rentOrderMapper.selectAll(offset, size, status, phone, orderNo);
        orders.forEach(this::fillStatusText);
        return orders;
    }

    @Override
    public RentOrderVO getOrderById(Long orderId) {
        RentOrderVO order = rentOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }
        fillStatusText(order);
        return order;
    }

    @Override
    @Transactional
    public RentOrderVO createOrder(RentOrderVO request) {
        checkCarAvailable(request.getCarId());
        checkUserExists(request.getUserId());

        String orderNo = generateOrderNo();
        RentOrderVO order = new RentOrderVO();
        order.setOrderNo(orderNo);
        order.setCarId(request.getCarId());
        order.setUserId(request.getUserId());
        order.setRentStartTime(request.getRentStartTime());
        order.setRentEndTime(request.getRentEndTime());
        order.setTotalAmount(request.getTotalAmount());
        order.setStatus(1);
        order.setBranchId(request.getBranchId());

        rentOrderMapper.insert(order);
        return getOrderById(order.getId());
    }

    @Override
    @Transactional
    public RentOrderVO updateOrder(Long orderId, RentOrderVO request) {
        RentOrderVO existingOrder = rentOrderMapper.selectById(orderId);
        if (existingOrder == null) {
            throw new BusinessException(404, "订单不存在");
        }

        if (request.getCarId() != null && !existingOrder.getCarId().equals(request.getCarId())) {
            checkCarAvailable(request.getCarId());
        }

        if (request.getUserId() != null && !existingOrder.getUserId().equals(request.getUserId())) {
            checkUserExists(request.getUserId());
        }

        RentOrderVO order = new RentOrderVO();
        order.setId(orderId);
        order.setOrderNo(existingOrder.getOrderNo());
        order.setCarId(request.getCarId() != null ? request.getCarId() : existingOrder.getCarId());
        order.setUserId(request.getUserId() != null ? request.getUserId() : existingOrder.getUserId());
        order.setRentStartTime(request.getRentStartTime() != null ? request.getRentStartTime() : existingOrder.getRentStartTime());
        order.setRentEndTime(request.getRentEndTime() != null ? request.getRentEndTime() : existingOrder.getRentEndTime());
        order.setTotalAmount(request.getTotalAmount() != null ? request.getTotalAmount() : existingOrder.getTotalAmount());
        order.setStatus(request.getStatus() != null ? request.getStatus() : existingOrder.getStatus());
        order.setBranchId(request.getBranchId() != null ? request.getBranchId() : existingOrder.getBranchId());

        rentOrderMapper.updateById(order);
        syncCarStatus(existingOrder.getCarId(), order.getCarId(), existingOrder.getStatus(), order.getStatus());
        return getOrderById(orderId);
    }

    @Override
    @Transactional
    public void deleteOrder(Long orderId) {
        RentOrderVO order = rentOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }

        if (order.getStatus() == 2) {
            throw new BusinessException(400, "已租出的订单无法删除");
        }

        rentOrderMapper.deleteById(orderId);
    }

    private void fillStatusText(RentOrderVO o) {
        o.setStatusText(STATUS_MAP.getOrDefault(o.getStatus(), "未知"));
    }

    private void syncCarStatus(Long oldCarId, Long newCarId, Integer oldStatus, Integer newStatus) {
        if (newStatus == null || newStatus.equals(oldStatus)) {
            return;
        }
        if (newStatus == 2) {
            carMapper.updateStatus(newCarId, 2);
        } else if (newStatus == 3) {
            carMapper.updateStatus(newCarId, 1);
        } else if (oldStatus != null && oldStatus == 2 && !oldCarId.equals(newCarId)) {
            carMapper.updateStatus(oldCarId, 1);
        }
    }

    private void checkCarAvailable(Long carId) {
        com.carrental.backend.entity.Car car = carMapper.selectById(carId);
        if (car == null) {
            throw new BusinessException(404, "车辆不存在");
        }
        if (car.getStatus() != 1) {
            throw new BusinessException(400, "车辆不可租");
        }
    }

    private void checkUserExists(Long userId) {
        com.carrental.backend.entity.User user = rentOrderMapper.selectUserById(userId);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
    }

    private String generateOrderNo() {
        LocalDateTime now = LocalDateTime.now();
        String timestamp = now.format(DATE_FORMATTER);
        String random = String.format("%03d", (int) (Math.random() * 1000));
        return timestamp + random;
    }
}

package honeyjoy.service;

import java.time.LocalDate;
import java.util.List;
import honeyjoy.model.order.Order;

public interface SalesService {
    double getDailySales(String employeeId, LocalDate date);
    double getWeeklySales(String employeeId, LocalDate startDate);
    double getMonthlySales(String employeeId, int year, int month);
    double getYearlySales(String employeeId, int year);
    double getSalesByDateRange(String employeeId, LocalDate start, LocalDate end);
    List<Order> getOrdersByDateRange(String employeeId, LocalDate start, LocalDate end);
}

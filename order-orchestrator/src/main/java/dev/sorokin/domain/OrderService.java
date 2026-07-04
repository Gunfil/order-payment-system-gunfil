package dev.sorokin.domain;

import dev.sorokin.api.OrderCreateRequestDto;
import dev.sorokin.tasks.TaskCreator;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderJpaRepository orderRepository;
    private final TaskCreator taskCreator;
    private final TransactionTemplate transactionTemplate;

    public OrderEntity createOrder(
            OrderCreateRequestDto requestDto
    ) {
        var order = OrderEntity.builder()
            .address(requestDto.address())
            .customerId(requestDto.customerId())
            .clientEstimate(requestDto.amount())
            .paymentStatus(PaymentStatus.NEW)
            .build();

        return transactionTemplate.execute(status -> {
            var createdOrder = orderRepository.save(order);
            long taskId = taskCreator.create(createdOrder.getId());
            log.info("Заказ и задача созданы: orderId={}, taskId={}",
                createdOrder.getId(), taskId);

            return createdOrder;
        });
    }

    public Optional<OrderEntity> findOrder(UUID id) {
        return orderRepository.findById(id);
    }
}

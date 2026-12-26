package com.example.order.service;

import com.example.order.model.Order;
import org.kie.kogito.Model;
import org.kie.kogito.process.Process;
import org.kie.kogito.process.ProcessInstance;
import org.kie.kogito.process.Processes;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class OrderProcessService {

    private static final Logger log = LoggerFactory.getLogger(OrderProcessService.class);
    private static final String PROCESS_ID = "orderApproval";

    private final Processes processes;

    public OrderProcessService(Processes processes) {
        this.processes = processes;
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> processOrder(Order order) {
        if (order.getId() == null || order.getId().isBlank()) {
            order.setId("ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        }
        order.setStatus("PROCESSING");

        Process<? extends Model> process = processes.processById(PROCESS_ID);
        if (process == null) {
            throw new IllegalStateException("BPMN process '" + PROCESS_ID + "' not found. Available: " + processes.processIds());
        }

        Model model = process.createModel();
        Map<String, Object> variables = new HashMap<>();
        variables.put("order", order);
        model.fromMap(variables);

        ProcessInstance<? extends Model> instance = startProcessInstance(process, model);
        instance.start();

        Order resultOrder = (Order) instance.variables().toMap().get("order");
        log.info("Processed order {} via jBPM process {} (instance {}): status={}, finalAmount={}, approved={}",
                resultOrder.getId(), PROCESS_ID, instance.id(),
                resultOrder.getStatus(), resultOrder.getFinalAmount(), resultOrder.isApproved());

        Map<String, Object> response = new HashMap<>();
        response.put("processInstanceId", instance.id());
        response.put("processStatus", instance.status());
        response.put("order", resultOrder);
        return response;
    }

    private <T extends Model> ProcessInstance<T> startProcessInstance(Process<T> process, Model model) {
        T typedModel = process.createModel();
        typedModel.fromMap(model.toMap());
        return process.createInstance(typedModel);
    }
}

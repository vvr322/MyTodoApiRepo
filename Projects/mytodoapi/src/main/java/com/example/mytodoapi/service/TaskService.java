package com.example.mytodoapi.service;

import com.example.mytodoapi.model.Task;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class TaskService {
    private final DynamoDbTable<Task> taskTable;

    public TaskService() {
        DynamoDbClient dynamoDbClient = DynamoDbClient.create();
        DynamoDbEnhancedClient enhancedClient = DynamoDbEnhancedClient.builder().dynamoDbClient(dynamoDbClient).build();
        taskTable = enhancedClient.table("TasksTable", TableSchema.fromBean(Task.class)); // DynamoDB table name
    }

    public Task createTask(Task task) {
        task.setId(UUID.randomUUID().toString());
        taskTable.putItem(task);
        return task;
    }

    public Task getTask(String id) {
        return taskTable.getItem(Key.builder().partitionValue(id).build());
    }

    public List<Task> getAllTasks() {
        return taskTable.scan().items().stream().collect(Collectors.toList());
    }

    public Task updateTask(Task task) {
        taskTable.updateItem(task);
        return task;
    }

    public void deleteTask(String id) {
        taskTable.deleteItem(Key.builder().partitionValue(id).build());
    }
}
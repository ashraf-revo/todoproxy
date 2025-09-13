package com.asrevo.todoproxy;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

@SpringBootApplication
@RestController
@Slf4j
public class TodoproxyApplication {

    public static void main(String[] args) {
        SpringApplication.run(TodoproxyApplication.class, args);
    }

    @Bean
    public TodoService todoService(RestClient.Builder builder) {
        RestClient restClient = builder.build();
        return HttpServiceProxyFactory.builderFor(RestClientAdapter.create(restClient)).build().createClient(TodoService.class);
    }

    @Bean
    public CommandLineRunner runner(TodoService todoService, DiscoveryClient discoveryClient, RestClient.Builder builder) {
        return args -> {
            log.info("builder {}", builder.getClass());
            log.info("services {}", discoveryClient.getServices());
            log.info("todo {}", todoService.getTodo(1L));
        };

    }

    @Bean
    @LoadBalanced
    public RestClient.Builder builder() {
        return RestClient.builder();
    }

    /**
     * example https://jsonplaceholder.typicode.com/todos/1
     */
    @HttpExchange("lb://todo/todos")
    public interface TodoService {
        @GetExchange("{id}")
        Todo getTodo(@PathVariable Long id);
    }

    public record Todo(Long userId, Long id, String title, Boolean completed) {

    }


}

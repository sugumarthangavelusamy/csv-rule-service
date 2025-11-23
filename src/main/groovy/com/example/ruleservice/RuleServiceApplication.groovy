package com.example.ruleservice

import org.springframework.retry.annotation.EnableRetry

@SpringBootApplication
@EnableRetry
class RuleServiceApplication {
    static void main(String[] args) {
        SpringApplication.run(RuleServiceApplication, args)
    }
}

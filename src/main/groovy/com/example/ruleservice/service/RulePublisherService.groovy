package com.example.ruleservice.service

import com.example.ruleservice.model.DepartmentRules
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.MediaType
import org.springframework.stereotype.Service
import org.springframework.web.client.RestTemplate

import org.springframework.retry.annotation.Backoff
import org.springframework.retry.annotation.Retryable
import org.springframework.web.client.HttpServerErrorException
import org.springframework.web.client.ResourceAccessException

@Service
class RulePublisherService {

    private final RestTemplate restTemplate
    
    @org.springframework.beans.factory.annotation.Value('${rules.system.base-url}')
    private String baseUrl

    @Autowired
    RulePublisherService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate
    }

    void publish(List<DepartmentRules> departmentRulesList) {
        // Sync: Delete rules for departments not in the CSV
        List<String> existingDepartments = fetchAllDepartments()
        List<String> newDepartments = departmentRulesList.collect { it.department }
        
        existingDepartments.each { department ->
            if (!newDepartments.contains(department)) {
                deleteRulesForDepartment(department)
            }
        }

        // Publish new/updated rules
        departmentRulesList.each { departmentRules ->
            try {
                publishSingleRule(departmentRules)
            } catch (Exception e) {
                throw new com.example.ruleservice.exception.RulePublishingException("Failed to publish rules for department ${departmentRules.department}: ${e.message}", e)
            }
        }
    }

    @Retryable(value = [HttpServerErrorException.class, ResourceAccessException.class], maxAttempts = 3, backoff = @Backoff(delay = 1000))
    void publishSingleRule(DepartmentRules departmentRules) {
        String url = "${baseUrl}/rules/department/${departmentRules.department}"
        HttpHeaders headers = new HttpHeaders()
        headers.setContentType(MediaType.APPLICATION_JSON)
        HttpEntity<DepartmentRules> request = new HttpEntity<>(departmentRules, headers)
        
        restTemplate.exchange(url, HttpMethod.PUT, request, Void.class)
    }

    @Retryable(value = [HttpServerErrorException.class, ResourceAccessException.class], maxAttempts = 3, backoff = @Backoff(delay = 1000))
    List<String> fetchAllDepartments() {
        try {
            return restTemplate.exchange("${baseUrl}/rules/departments", HttpMethod.GET, null, new org.springframework.core.ParameterizedTypeReference<List<String>>() {}).body
        } catch (Exception e) {
            throw new com.example.ruleservice.exception.RulePublishingException("Failed to fetch all departments: ${e.message}", e)
        }
    }

    @Retryable(value = [HttpServerErrorException.class, ResourceAccessException.class], maxAttempts = 3, backoff = @Backoff(delay = 1000))
    void deleteRulesForDepartment(String department) {
        try {
            restTemplate.delete("${baseUrl}/rules/department/${department}")
        } catch (Exception e) {
            throw new com.example.ruleservice.exception.RulePublishingException("Failed to delete rules for department ${department}: ${e.message}", e)
        }
    }
}

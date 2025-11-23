package com.example.ruleservice.service

import com.example.ruleservice.exception.RulePublishingException
import com.example.ruleservice.model.DepartmentRules
import org.springframework.http.HttpEntity
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import org.springframework.web.client.HttpClientErrorException
import org.springframework.web.client.HttpServerErrorException
import org.springframework.web.client.ResourceAccessException
import org.springframework.web.client.RestTemplate
import spock.lang.Specification

class RulePublisherServiceSpec extends Specification {

    RestTemplate restTemplate = Mock()
    RulePublisherService service

    def setup() {
        service = new RulePublisherService(restTemplate)
        service.baseUrl = "http://example.com"
    }

    def "should publish rules successfully"() {
        given:
        def rules = [new DepartmentRules(department: "music", rules: [])]

        when:
        service.publish(rules)

        then:
        1 * restTemplate.exchange("http://example.com/rules/department/music", HttpMethod.PUT, _ as HttpEntity, Void.class)
    }

    def "should throw RulePublishingException on 4xx error"() {
        given:
        def rules = [new DepartmentRules(department: "music", rules: [])]
        restTemplate.exchange(*_) >> { throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Bad Request") }

        when:
        service.publish(rules)

        then:
        def e = thrown(RulePublishingException)
        e.message.contains("Failed to publish rules for department music: 400 Bad Request")
    }

    def "should throw RulePublishingException on 5xx error"() {
        given:
        def rules = [new DepartmentRules(department: "music", rules: [])]
        restTemplate.exchange(*_) >> { throw new HttpServerErrorException(HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error") }

        when:
        service.publish(rules)

        then:
        def e = thrown(RulePublishingException)
        e.message.contains("Failed to publish rules for department music: 500 Internal Server Error")
    }

    def "should throw RulePublishingException on connection error"() {
        given:
        def rules = [new DepartmentRules(department: "music", rules: [])]
        restTemplate.exchange(*_) >> { throw new ResourceAccessException("Connection refused") }

        when:
        service.publish(rules)

        then:
        def e = thrown(RulePublishingException)
        e.message.contains("Failed to connect to rule system for department music")
    }

    def "should delete rules for missing departments"() {
        given:
        def rules = [new DepartmentRules(department: "music", rules: [])]
        def existingDepartments = ["music", "movies"]
        
        // Mock fetchAllDepartments
        restTemplate.exchange("http://example.com/rules/departments", HttpMethod.GET, null, _ as org.springframework.core.ParameterizedTypeReference) >> 
            new org.springframework.http.ResponseEntity(existingDepartments, HttpStatus.OK)

        when:
        service.publish(rules)

        then:
        // Verify music is published
        1 * restTemplate.exchange("http://example.com/rules/department/music", HttpMethod.PUT, _ as HttpEntity, Void.class)
        
        // Verify movies is deleted
        1 * restTemplate.delete("http://example.com/rules/department/movies")
    }

    def "should not delete rules if all departments are present"() {
        given:
        def rules = [new DepartmentRules(department: "music", rules: [])]
        def existingDepartments = ["music"]
        
        restTemplate.exchange("http://example.com/rules/departments", HttpMethod.GET, null, _ as org.springframework.core.ParameterizedTypeReference) >> 
            new org.springframework.http.ResponseEntity(existingDepartments, HttpStatus.OK)

        when:
        service.publish(rules)

        then:
        1 * restTemplate.exchange("http://example.com/rules/department/music", HttpMethod.PUT, _ as HttpEntity, Void.class)
        0 * restTemplate.delete(_)
    }

    def "should throw RulePublishingException when fetch fails"() {
        given:
        def rules = [new DepartmentRules(department: "music", rules: [])]
        restTemplate.exchange("http://example.com/rules/departments", _, _, _) >> { throw new HttpServerErrorException(HttpStatus.INTERNAL_SERVER_ERROR) }

        when:
        service.publish(rules)

        then:
        def e = thrown(RulePublishingException)
        e.message.contains("Failed to fetch all departments")
    }

    def "should throw RulePublishingException when delete fails"() {
        given:
        def rules = [new DepartmentRules(department: "music", rules: [])]
        def existingDepartments = ["music", "movies"]
        
        restTemplate.exchange("http://example.com/rules/departments", HttpMethod.GET, null, _ as org.springframework.core.ParameterizedTypeReference) >> 
            new org.springframework.http.ResponseEntity(existingDepartments, HttpStatus.OK)
            
        restTemplate.delete("http://example.com/rules/department/movies") >> { throw new HttpServerErrorException(HttpStatus.INTERNAL_SERVER_ERROR) }

        when:
        service.publish(rules)

        then:
        def e = thrown(RulePublishingException)
        e.message.contains("Failed to delete rules for department movies")
    }
}

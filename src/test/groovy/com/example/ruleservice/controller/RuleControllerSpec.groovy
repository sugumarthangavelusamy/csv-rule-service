package com.example.ruleservice.controller

import com.example.ruleservice.model.DepartmentRules
import com.example.ruleservice.model.RawRule
import com.example.ruleservice.service.CsvParserService
import com.example.ruleservice.service.RulePublisherService
import com.example.ruleservice.service.RuleTransformationService
import org.springframework.http.MediaType
import org.springframework.mock.web.MockMultipartFile
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import spock.lang.Specification

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

class RuleControllerSpec extends Specification {

    CsvParserService csvParserService = Mock(CsvParserService)
    RuleTransformationService ruleTransformationService = Mock(RuleTransformationService)
    RulePublisherService rulePublisherService = Mock(RulePublisherService)
    RuleController controller = new RuleController(csvParserService, ruleTransformationService, rulePublisherService)
    MockMvc mockMvc = MockMvcBuilders.standaloneSetup(controller).build()

    def "should handle file upload and process rules"() {
        given:
        def file = new MockMultipartFile("file", "rules.csv", "text/csv", "content".getBytes())
        def rawRules = [new RawRule()]
        def departmentRules = [new DepartmentRules()]

        when:
        def result = mockMvc.perform(multipart("/api/rules/upload").file(file))

        then:
        1 * csvParserService.parse(_) >> rawRules
        1 * ruleTransformationService.transform(rawRules) >> departmentRules
        1 * rulePublisherService.publish(departmentRules)
        result.andExpect(status().isOk())
    }
}

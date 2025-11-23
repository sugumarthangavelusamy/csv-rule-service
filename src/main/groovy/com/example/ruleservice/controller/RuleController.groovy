package com.example.ruleservice.controller

import com.example.ruleservice.model.DepartmentRules
import com.example.ruleservice.model.RawRule
import com.example.ruleservice.service.CsvParserService
import com.example.ruleservice.service.RulePublisherService
import com.example.ruleservice.service.RuleTransformationService
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartFile

@RestController
@RequestMapping("/api/rules")
class RuleController {

    private final CsvParserService csvParserService
    private final RuleTransformationService ruleTransformationService
    private final RulePublisherService rulePublisherService

    @Autowired
    RuleController(CsvParserService csvParserService,
                   RuleTransformationService ruleTransformationService,
                   RulePublisherService rulePublisherService) {
        this.csvParserService = csvParserService
        this.ruleTransformationService = ruleTransformationService
        this.rulePublisherService = rulePublisherService
    }

    @PostMapping("/upload")
    ResponseEntity<String> uploadRules(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body("File is empty")
        }

        try {
            List<RawRule> rawRules = csvParserService.parse(file)
            List<DepartmentRules> departmentRulesList = ruleTransformationService.transform(rawRules)
            rulePublisherService.publish(departmentRulesList)
            return ResponseEntity.ok("Rules processed and published successfully")
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error processing rules: " + e.message)
        }
    }
}

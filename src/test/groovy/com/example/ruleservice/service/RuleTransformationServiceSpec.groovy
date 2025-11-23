package com.example.ruleservice.service

import com.example.ruleservice.model.DepartmentRules
import com.example.ruleservice.model.RawRule
import spock.lang.Specification

class RuleTransformationServiceSpec extends Specification {

    RuleTransformationService service = new RuleTransformationService()

    def "should transform raw rules to department rules"() {
        given:
        def rawRules = [
            new RawRule(department: "music", specificationName1: "genre", specificationValue1: "rock", specificationOperation1: "equals", specificationName2: "year", specificationValue2: "2000", specificationOperation2: "gt", resultedValue: "classic"),
            new RawRule(department: "music", specificationName1: "genre", specificationValue1: "pop", specificationOperation1: "equals", specificationName2: "year", specificationValue2: "2020", specificationOperation2: "gt", resultedValue: "modern"),
            new RawRule(department: "movies", specificationName1: "genre", specificationValue1: "action", specificationOperation1: "equals", specificationName2: "rating", specificationValue2: "8", specificationOperation2: "gt", resultedValue: "hit")
        ]

        when:
        List<DepartmentRules> result = service.transform(rawRules)

        then:
        result.size() == 2
        
        def musicRules = result.find { it.department == "music" }
        musicRules.rules.size() == 2
        musicRules.rules[0].result == "classic"
        musicRules.rules[0].specifications.size() == 2
        musicRules.rules[0].specifications[0].name == "genre"
        musicRules.rules[0].specifications[0].value == "rock"
        
        def movieRules = result.find { it.department == "movies" }
        movieRules.rules.size() == 1
        movieRules.rules[0].result == "hit"
    }
}

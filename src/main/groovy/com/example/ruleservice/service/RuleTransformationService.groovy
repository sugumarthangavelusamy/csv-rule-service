package com.example.ruleservice.service

import com.example.ruleservice.model.DepartmentRules
import com.example.ruleservice.model.RawRule
import com.example.ruleservice.model.Rule
import com.example.ruleservice.model.Specification
import org.springframework.stereotype.Service

@Service
class RuleTransformationService {

    List<DepartmentRules> transform(List<RawRule> rawRules) {
        Map<String, List<RawRule>> groupedByDepartment = rawRules.groupBy { it.department }

        return groupedByDepartment.collect { department, rules ->
            new DepartmentRules(
                department: department,
                rules: rules.collect { rawRule ->
                    new Rule(
                        result: rawRule.resultedValue,
                        specifications: [
                            new Specification(name: rawRule.specificationName1, value: rawRule.specificationValue1, operation: rawRule.specificationOperation1),
                            new Specification(name: rawRule.specificationName2, value: rawRule.specificationValue2, operation: rawRule.specificationOperation2)
                        ]
                    )
                }
            )
        }
    }
}

package com.example.ruleservice.model

class DepartmentRules {
    String department
    List<Rule> rules = []
}

class Rule {
    List<Specification> specifications = []
    String result
}

class Specification {
    String name
    String value
    String operation
}

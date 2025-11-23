package com.example.ruleservice.model

import com.opencsv.bean.CsvBindByName

class RawRule {
    @CsvBindByName(column = "department")
    String department

    @CsvBindByName(column = "specificationName1")
    String specificationName1

    @CsvBindByName(column = "specificatonValue1")
    String specificationValue1

    @CsvBindByName(column = "SpecificationOperation1")
    String specificationOperation1

    @CsvBindByName(column = "specificationName2")
    String specificationName2

    @CsvBindByName(column = "specificatonValue2")
    String specificationValue2

    @CsvBindByName(column = "SpecificationOperation2")
    String specificationOperation2

    @CsvBindByName(column = "resultedValue")
    String resultedValue
}

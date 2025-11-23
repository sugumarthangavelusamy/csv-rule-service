package com.example.ruleservice.service

import com.example.ruleservice.model.RawRule
import org.springframework.mock.web.MockMultipartFile
import spock.lang.Specification

class CsvParserServiceSpec extends Specification {

    CsvParserService service = new CsvParserService()

    def "should parse valid CSV file correctly"() {
        given:
        def csvContent = """department,specificationName1,specificatonValue1,SpecificationOperation1,specificationName2,specificatonValue2,SpecificationOperation2,resultedValue
music,genre,rock,equals,year,2000,greater_than,classic_rock
movies,genre,action,equals,rating,8,greater_than,blockbuster"""
        def file = new MockMultipartFile("file", "rules.csv", "text/csv", csvContent.getBytes())

        when:
        List<RawRule> result = service.parse(file)

        then:
        result.size() == 2
        result[0].department == "music"
        result[0].specificationName1 == "genre"
        result[0].specificationValue1 == "rock"
        result[0].specificationOperation1 == "equals"
        result[0].specificationName2 == "year"
        result[0].specificationValue2 == "2000"
        result[0].specificationOperation2 == "greater_than"
        result[0].resultedValue == "classic_rock"
    }

    def "should throw exception for empty file"() {
        given:
        def file = new MockMultipartFile("file", "empty.csv", "text/csv", new byte[0])

        when:
        service.parse(file)

        then:
        thrown(IllegalArgumentException)
    }
}

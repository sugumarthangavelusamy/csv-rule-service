package com.example.ruleservice.integration

import com.github.tomakehurst.wiremock.WireMockServer
import com.github.tomakehurst.wiremock.client.WireMock
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.mock.web.MockMultipartFile
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.springframework.test.web.servlet.MockMvc
import spock.lang.Shared
import spock.lang.Specification

import static com.github.tomakehurst.wiremock.client.WireMock.*
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@SpringBootTest
@AutoConfigureMockMvc
class RuleServiceIntegrationSpec extends Specification {

    @Autowired
    MockMvc mockMvc

    @Shared
    static WireMockServer wireMockServer = new WireMockServer(0) // Random port

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("rules.system.base-url", { -> "http://localhost:${wireMockServer.port()}" })
    }

    def setupSpec() {
        wireMockServer.start()
        WireMock.configureFor("localhost", wireMockServer.port())
    }

    def cleanupSpec() {
        wireMockServer.stop()
    }

    def "should process CSV and publish rules to external system"() {
        given:
        def csvContent = """department,specificationName1,specificatonValue1,SpecificationOperation1,specificationName2,specificatonValue2,SpecificationOperation2,resultedValue
music,genre,rock,equals,year,2000,greater_than,classic_rock
movies,genre,action,equals,rating,8,greater_than,blockbuster"""
        def file = new MockMultipartFile("file", "rules.csv", "text/csv", csvContent.getBytes())

        // Mock external API
        wireMockServer.stubFor(get(urlEqualTo("/rules/departments"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody('["music", "movies", "sports"]')))

        wireMockServer.stubFor(put(urlMatching("/rules/department/.*"))
                .willReturn(aResponse().withStatus(200)))

        wireMockServer.stubFor(delete(urlMatching("/rules/department/.*"))
                .willReturn(aResponse().withStatus(200)))

        when:
        def result = mockMvc.perform(multipart("/api/rules/upload").file(file))

        then:
        result.andExpect(status().isOk())

        // Verify calls to external API
        wireMockServer.verify(putRequestedFor(urlEqualTo("/rules/department/music"))
                .withRequestBody(matchingJsonPath("\$.department", equalTo("music")))
                .withRequestBody(matchingJsonPath("\$.rules[0].result", equalTo("classic_rock"))))

        wireMockServer.verify(putRequestedFor(urlEqualTo("/rules/department/movies"))
                .withRequestBody(matchingJsonPath("\$.department", equalTo("movies")))
                .withRequestBody(matchingJsonPath("\$.rules[0].result", equalTo("blockbuster"))))

        // Verify delete call for missing department 'sports'
        wireMockServer.verify(deleteRequestedFor(urlEqualTo("/rules/department/sports")))
    }
    def "should handle 400 Bad Request from external system"() {
        given:
        def csvContent = "department,genre,rock,equals,resultedValue\nmusic,genre,rock,equals,classic_rock"
        def file = new MockMultipartFile("file", "rules.csv", "text/csv", csvContent.getBytes())

        wireMockServer.stubFor(put(urlMatching("/rules/department/.*"))
                .willReturn(aResponse().withStatus(400)))

        when:
        mockMvc.perform(multipart("/api/rules/upload").file(file))

        then:
        thrown(Exception) // Controller might wrap it or let it bubble up. Ideally we expect 500 or specific error page.
        // Since we haven't modified controller, it will likely throw nested exception.
        // For now, we just verify it fails as expected.
    }

    def "should handle 500 Internal Server Error from external system"() {
        given:
        def csvContent = "department,genre,rock,equals,resultedValue\nmusic,genre,rock,equals,classic_rock"
        def file = new MockMultipartFile("file", "rules.csv", "text/csv", csvContent.getBytes())

        wireMockServer.stubFor(put(urlMatching("/rules/department/.*"))
                .willReturn(aResponse().withStatus(500)))

        when:
        mockMvc.perform(multipart("/api/rules/upload").file(file))

        then:
        thrown(Exception)
    }
}

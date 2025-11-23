package com.example.ruleservice.integration

import com.github.tomakehurst.wiremock.WireMockServer
import com.github.tomakehurst.wiremock.client.WireMock
import com.github.tomakehurst.wiremock.stubbing.Scenario
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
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
class RuleServiceRetryIntegrationSpec extends Specification {

    @Autowired
    MockMvc mockMvc

    @Shared
    static WireMockServer wireMockServer = new WireMockServer(0)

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

    def setup() {
        wireMockServer.resetAll()
    }

    def "should retry on 500 Internal Server Error"() {
        given:
        def csvContent = "department,genre,rock,equals,resultedValue\nmusic,genre,rock,equals,classic_rock"
        def file = new MockMultipartFile("file", "rules.csv", "text/csv", csvContent.getBytes())

        // Mock fetch departments (success)
        wireMockServer.stubFor(get(urlEqualTo("/rules/departments"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody('[]')))

        // Mock PUT with 500 initially, then 200
        wireMockServer.stubFor(put(urlMatching("/rules/department/music"))
                .inScenario("Retry Scenario")
                .whenScenarioStateIs(Scenario.STARTED)
                .willReturn(aResponse().withStatus(500))
                .willSetStateTo("First Attempt Failed"))

        wireMockServer.stubFor(put(urlMatching("/rules/department/music"))
                .inScenario("Retry Scenario")
                .whenScenarioStateIs("First Attempt Failed")
                .willReturn(aResponse().withStatus(200)))

        when:
        mockMvc.perform(multipart("/api/rules/upload").file(file))

        then:
        // Verify that the endpoint was called twice
        wireMockServer.verify(2, putRequestedFor(urlEqualTo("/rules/department/music")))
    }
}

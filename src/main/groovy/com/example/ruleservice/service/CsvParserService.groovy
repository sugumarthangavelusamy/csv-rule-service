package com.example.ruleservice.service

import com.example.ruleservice.model.RawRule
import com.opencsv.bean.CsvToBeanBuilder
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile

@Service
class CsvParserService {

    List<RawRule> parse(MultipartFile file) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("File is empty")
        }

        try (Reader reader = new BufferedReader(new InputStreamReader(file.inputStream))) {
            return new CsvToBeanBuilder<RawRule>(reader)
                    .withType(RawRule.class)
                    .withIgnoreLeadingWhiteSpace(true)
                    .build()
                    .parse()
        }
    }
}

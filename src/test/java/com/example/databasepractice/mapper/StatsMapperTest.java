package com.example.databasepractice.mapper;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class StatsMapperTest {

    @Autowired
    private StatsMapper statsMapper;

    @Test
    void salesTrendWorksWithMysqlOnlyFullGroupBy() {
        assertThat(statsMapper.salesTrend())
                .isNotEmpty()
                .allSatisfy(row -> {
                    assertThat(row.saleDate()).matches("\\d{4}-\\d{2}-\\d{2}");
                    assertThat(row.orderCount()).isGreaterThan(0);
                    assertThat(row.revenue()).isNotNull();
                });
    }
}
